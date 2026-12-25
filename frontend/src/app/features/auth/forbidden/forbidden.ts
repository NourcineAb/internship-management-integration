import { Component, computed, inject } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../../core/auth/auth.service';
import { I18nService } from '../../../core/i18n/i18n.service';
import { ToastService } from '../../../core/services/toast.service';
import { Icon } from '../../../shared/components/icon/icon';
import { normalizeApiError } from '../../../shared/models/api-error';

@Component({
  selector: 'app-forbidden',
  imports: [RouterLink, Icon],
  template: `
    <div class="auth auth--center">
      <main class="auth__panel">
        <div class="auth__card auth__card--center">
          <span class="empty__icon empty__icon--lg">
            <app-icon name="lock" [size]="26" />
          </span>
          <h2>{{ authMsgs().forbiddenTitle }}</h2>
          <p class="lead">
            @if (roleUnavailable()) {
              {{ authMsgs().forbiddenRoleUnavailable }}
            } @else {
              {{ authMsgs().forbiddenNoRights }}
            }
          </p>
          <div class="row row--center">
            @if (canReturnHome()) {
              <a class="btn btn--primary" [routerLink]="homePath()">{{
                authMsgs().returnHome
              }}</a>
            }
            @if (isAuthenticated()) {
              <button class="btn btn--ghost" type="button" (click)="logout()">{{
                authMsgs().logoutButton
              }}</button>
            } @else {
              <a class="btn btn--primary" routerLink="/login">{{ authMsgs().login }}</a>
            }
          </div>
        </div>
      </main>
    </div>
  `,
})
export class Forbidden {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly toast = inject(ToastService);
  protected readonly i18n = inject(I18nService);

  protected readonly authMsgs = computed(() => this.i18n.msgs().auth);

  protected readonly isAuthenticated = this.auth.isAuthenticated;
  protected readonly homePath = this.auth.homePath;
  protected readonly roleUnavailable = computed(
    () => this.auth.user()?.role === 'INDUSTRIAL_SUPERVISOR',
  );
  protected readonly canReturnHome = computed(
    () => this.auth.isAuthenticated() && this.auth.homePath() !== '/forbidden',
  );

  protected async logout(): Promise<void> {
    try {
      await this.auth.logout();
      await this.router.navigateByUrl('/login');
    } catch (error) {
      this.toast.error(normalizeApiError(error).message);
    }
  }
}
