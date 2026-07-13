import { Component, OnInit, inject } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../auth.service';

@Component({
  selector: 'app-oauth-callback',
  template: '<p>Completing sign in...</p>',
})
export class OAuthCallbackComponent implements OnInit {
  private readonly router = inject(Router);
  private readonly authService = inject(AuthService);

  ngOnInit(): void {
    const params = new URLSearchParams(window.location.search);
    this.authService.storeOAuthCallback(params);
    this.router.navigate(['/dashboard']);
  }
}
