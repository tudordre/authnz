import { Component, inject, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { AuthService } from '../auth.service';
import { environment } from '../../../environments/environment';

@Component({
  selector: 'app-login',
  imports: [ReactiveFormsModule],
  templateUrl: './login.component.html',
  styleUrl: './login.component.css',
})
export class LoginComponent implements OnInit {
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);
  private readonly formBuilder = inject(FormBuilder);
  private readonly http = inject(HttpClient);

  protected readonly errorMessage = signal<string | null>(null);
  protected readonly loading = signal(false);
  protected readonly oauthProviders = signal<string[]>([]);

  protected readonly form = this.formBuilder.nonNullable.group({
    username: ['', Validators.required],
    password: ['', Validators.required],
  });

  ngOnInit(): void {
    const oauthError = new URLSearchParams(window.location.search).get('oauth_error');
    if (oauthError) {
      this.errorMessage.set(oauthError);
    }

    this.http.get<string[]>(`${environment.apiUrl}/api/auth/oauth-providers`).subscribe({
      next: (providers) => this.oauthProviders.set(providers),
      error: () => this.oauthProviders.set([]),
    });
  }

  protected signIn(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.loading.set(true);
    this.errorMessage.set(null);
    const { username, password } = this.form.getRawValue();

    this.authService.login(username, password).subscribe({
      next: () => {
        this.loading.set(false);
        this.router.navigate(['/dashboard']);
      },
      error: (error: { error?: { message?: string } }) => {
        this.loading.set(false);
        this.errorMessage.set(error.error?.message ?? 'Invalid username or password');
      },
    });
  }

  protected signInWithGoogle(): void {
    window.location.href = this.authService.getOAuthLoginUrl('google');
  }

  protected signInWithFacebook(): void {
    window.location.href = this.authService.getOAuthLoginUrl('facebook');
  }
}
