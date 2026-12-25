import { Injectable, computed, inject, signal } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { firstValueFrom } from 'rxjs';
import type {
  CurrentUser,
  LoginPayload,
  PasswordChangePayload,
  Role,
} from '../../shared/models/api.models';
import { normalizeApiError } from '../../shared/models/api-error';
import { CsrfService } from './csrf.service';

export type AuthStatus = 'loading' | 'anonymous' | 'authenticated';

interface AuthState {
  status: AuthStatus;
  user: CurrentUser | null;
}

export function homeForRole(role: Role | null | undefined): string {
  switch (role) {
    case 'PEDAGOGICAL_ADMIN':
      return '/app/admin';
    case 'SUPERVISOR_TEACHER':
      return '/teacher';
    case 'STUDENT':
      return '/student';
    default:
      return '/forbidden';
  }
}

/** État d'authentification global, alimenté par les endpoints de la Phase 1. */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly csrf = inject(CsrfService);
  private readonly state = signal<AuthState>({ status: 'loading', user: null });
  readonly restoreError = signal<string | null>(null);

  readonly user = computed(() => this.state().user);
  readonly status = computed(() => this.state().status);
  readonly isAuthenticated = computed(() => this.state().status === 'authenticated');
  readonly mustChangePassword = computed(() => this.state().user?.mustChangePassword === true);
  readonly homePath = computed(() => homeForRole(this.state().user?.role));

  /** Vérifie la session existante au démarrage (GET /api/auth/me). */
  async restore(): Promise<void> {
    this.restoreError.set(null);
    try {
      const user = await firstValueFrom(this.http.get<CurrentUser>('/api/auth/me'));
      this.state.set({ status: 'authenticated', user });
    } catch (error) {
      this.state.set({ status: 'anonymous', user: null });
      if (!(error instanceof HttpErrorResponse) || error.status !== 401) {
        this.restoreError.set(normalizeApiError(error).message);
      }
    }
  }

  async login(email: string, password: string): Promise<CurrentUser> {
    this.restoreError.set(null);
    const payload: LoginPayload = { email, password };
    const user = await firstValueFrom(this.http.post<CurrentUser>('/api/auth/login', payload));
    this.state.set({ status: 'authenticated', user });
    return user;
  }

  async logout(): Promise<void> {
    try {
      await firstValueFrom(this.http.post<void>('/api/auth/logout', null));
    } catch (error) {
      if (!(error instanceof HttpErrorResponse) || error.status !== 401) {
        throw error;
      }
    }
    this.state.set({ status: 'anonymous', user: null });
    this.csrf.reset();
  }

  async changePassword(currentPassword: string, newPassword: string): Promise<void> {
    const payload: PasswordChangePayload = { currentPassword, newPassword };
    await firstValueFrom(this.http.post<void>('/api/auth/change-password', payload));
    // Le backend a levé mustChangePassword et rafraîchi le principal de session.
    await this.restore();
  }

  markAnonymous(): void {
    this.state.set({ status: 'anonymous', user: null });
  }
}
