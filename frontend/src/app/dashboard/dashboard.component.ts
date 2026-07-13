import { Component, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { AuthService } from '../auth/auth.service';
import { ActionResponse } from '../core/models';
import { environment } from '../../environments/environment';

interface ActionResult {
  label: string;
  status: 'idle' | 'success' | 'error';
  message: string;
}

@Component({
  selector: 'app-dashboard',
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.css',
})
export class DashboardComponent {
  private readonly http = inject(HttpClient);
  private readonly authService = inject(AuthService);

  protected readonly user = this.authService.user;
  protected readonly results = signal<ActionResult[]>([
    { label: 'Run as Admin', status: 'idle', message: '' },
    { label: 'Run as Member', status: 'idle', message: '' },
    { label: 'Run as Super Admin', status: 'idle', message: '' },
  ]);

  protected runAction(index: number, endpoint: string): void {
    this.http.post<ActionResponse>(`${environment.apiUrl}${endpoint}`, {}).subscribe({
      next: (response) => {
        this.updateResult(index, 'success', response.message);
      },
      error: (error) => {
        const message =
          error.status === 403
            ? 'You are not authorized for this action'
            : (error.error?.message ?? 'Request failed');
        this.updateResult(index, 'error', message);
      },
    });
  }

  protected runAdmin(): void {
    this.runAction(0, '/api/actions/admin');
  }

  protected runMember(): void {
    this.runAction(1, '/api/actions/member');
  }

  protected runSuperAdmin(): void {
    this.runAction(2, '/api/actions/super-admin');
  }

  protected logout(): void {
    this.authService.logout();
  }

  private updateResult(index: number, status: 'success' | 'error', message: string): void {
    this.results.update((current) =>
      current.map((item, itemIndex) =>
        itemIndex === index ? { ...item, status, message } : item,
      ),
    );
  }
}
