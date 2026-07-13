import { Injectable, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { environment } from '../../environments/environment';
import { TokenResponse } from '../core/models';

const ACCESS_TOKEN_KEY = 'authnz_access_token';
const REFRESH_TOKEN_KEY = 'authnz_refresh_token';
const USER_KEY = 'authnz_user';

export interface AuthUser {
  username?: string;
  email?: string;
  roles: string[];
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly currentUser = signal<AuthUser | null>(this.loadUser());

  constructor(
    private readonly http: HttpClient,
    private readonly router: Router,
  ) {
    this.restoreSession();
  }

  readonly user = this.currentUser.asReadonly();

  isAuthenticated(): boolean {
    return !!this.getAccessToken();
  }

  hasRole(role: string): boolean {
    return this.currentUser()?.roles.includes(role) ?? false;
  }

  login(username: string, password: string): Observable<TokenResponse> {
    return this.http
      .post<TokenResponse>(`${environment.apiUrl}/api/auth/login`, { username, password })
      .pipe(tap((response) => this.storeSession(response)));
  }

  storeOAuthCallback(params: URLSearchParams): void {
    const accessToken = params.get('access_token');
    const refreshToken = params.get('refresh_token');
    if (!accessToken || !refreshToken) {
      return;
    }

    const roles = (params.get('roles') ?? '')
      .split(',')
      .map((role) => role.trim())
      .filter(Boolean);

    this.storeSession({
      accessToken,
      refreshToken,
      tokenType: params.get('token_type') ?? 'Bearer',
      expiresIn: Number(params.get('expires_in') ?? 0),
      username: params.get('username') ?? undefined,
      email: params.get('email') ?? undefined,
      roles,
    });
  }

  logout(): void {
    localStorage.removeItem(ACCESS_TOKEN_KEY);
    localStorage.removeItem(REFRESH_TOKEN_KEY);
    localStorage.removeItem(USER_KEY);
    this.currentUser.set(null);
    this.router.navigate(['/login']);
  }

  getAccessToken(): string | null {
    return localStorage.getItem(ACCESS_TOKEN_KEY);
  }

  getOAuthLoginUrl(provider: 'google' | 'facebook'): string {
    return `${environment.apiUrl}/oauth2/authorization/${provider}`;
  }

  private restoreSession(): void {
    const user = this.loadUser();
    if (user && this.getAccessToken()) {
      this.currentUser.set(user);
    }
  }

  private storeSession(response: TokenResponse): void {
    localStorage.setItem(ACCESS_TOKEN_KEY, response.accessToken);
    localStorage.setItem(REFRESH_TOKEN_KEY, response.refreshToken);
    const user: AuthUser = {
      username: response.username,
      email: response.email,
      roles: response.roles ?? [],
    };
    localStorage.setItem(USER_KEY, JSON.stringify(user));
    this.currentUser.set(user);
  }

  private loadUser(): AuthUser | null {
    const raw = localStorage.getItem(USER_KEY);
    if (!raw) {
      return null;
    }
    try {
      return JSON.parse(raw) as AuthUser;
    } catch {
      return null;
    }
  }
}
