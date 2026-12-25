import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { I18nService } from '../../../core/i18n/i18n.service';
import { InternshipApi } from '../../../core/services/internship-api.service';
import { Badge } from '../../../shared/components/badge/badge';
import { EmptyState } from '../../../shared/components/empty-state/empty-state';
import { Icon } from '../../../shared/components/icon/icon';
import { Loading } from '../../../shared/components/loading/loading';
import { PageHeader } from '../../../shared/components/page-header/page-header';
import { normalizeApiError } from '../../../shared/models/api-error';
import type { Internship, InternshipStatus } from '../../../shared/models/api.models';
import { INTERNSHIP_STATUS_TONES } from '../../../shared/models/labels';

@Component({
  selector: 'app-student-dashboard',
  imports: [RouterLink, Badge, EmptyState, Icon, Loading, PageHeader],
  template: `
    <app-page-header [title]="t().title" [subtitle]="t().subtitle">
      <a class="btn btn--primary btn--sm" routerLink="/student/internships/new">
        <app-icon name="plus" /> {{ t().declareInternship }}
      </a>
    </app-page-header>
    @if (error()) {
      <div class="alert alert--error" role="alert">{{ error() }}</div>
    }
    @if (loading()) {
      <app-loading />
    } @else {
      <div class="grid grid--stats">
        <div class="stat stat--accent">
          <span class="stat__label">{{ t().myInternships }}</span
          ><span class="stat__value">{{ internships().length }}</span
          ><span class="stat__hint">{{ t().myInternshipsHint }}</span>
        </div>
        <div class="stat">
          <span class="stat__label">{{ t().inProgress }}</span
          ><span class="stat__value">{{ inProgress() }}</span
          ><span class="stat__hint">{{ t().inProgressHint }}</span>
        </div>
        <div class="stat">
          <span class="stat__label">{{ t().toFollow }}</span
          ><span class="stat__value">{{ pending() }}</span
          ><span class="stat__hint">{{ t().toFollowHint }}</span>
        </div>
      </div>
      <section class="card section">
        <div class="card__head">
          <h2 class="card__title">{{ t().myInternship }}</h2>
          <a class="link-btn" routerLink="/student/internships">{{ t().allInternships }}</a>
        </div>
        @if (latest(); as item) {
          <div class="card__body stack">
            <div class="row">
              <a class="cell-title" [routerLink]="['/student/internships', item.id]">{{
                item.title
              }}</a
              ><app-badge [label]="statusLabel(item.status)" [tone]="statusTone(item.status)" />
            </div>
            <div class="kv">
              <div>
                <div class="kv__label">{{ t().company }}</div>
                <div class="kv__value">{{ item.companyName ?? '—' }}</div>
              </div>
              <div>
                <div class="kv__label">{{ t().period }}</div>
                <div class="kv__value">
                  {{ formatDate(item.startDate) }} – {{ formatDate(item.endDate) }}
                </div>
              </div>
              <div>
                <div class="kv__label">{{ t().supervisor }}</div>
                <div class="kv__value">{{ item.teacherFirstName }} {{ item.teacherLastName }}</div>
              </div>
            </div>
            <a class="btn btn--primary btn--sm" [routerLink]="['/student/internships', item.id]"
              >{{ t().openTracking }}</a
            >
          </div>
        } @else {
          <app-empty-state icon="work" [title]="t().emptyTitle" [text]="t().emptyText" />
        }
      </section>
    }
  `,
})
export class StudentDashboard {
  private readonly api = inject(InternshipApi);
  private readonly i18n = inject(I18nService);

  protected readonly t = computed(() => this.i18n.msgs().page.studentDashboard);

  protected readonly loading = signal(true);
  protected readonly error = signal<string | null>(null);
  protected readonly internships = signal<Internship[]>([]);
  protected readonly latest = computed(
    () => [...this.internships()].sort((a, b) => b.updatedAt.localeCompare(a.updatedAt))[0] ?? null,
  );
  protected readonly inProgress = computed(
    () => this.internships().filter((item) => item.status === 'IN_PROGRESS').length,
  );
  protected readonly pending = computed(
    () =>
      this.internships().filter(
        (item) =>
          item.status === 'DRAFT' || item.status === 'SUBMITTED' || item.status === 'VALIDATED',
      ).length,
  );
  constructor() {
    void this.load();
  }
  protected statusLabel(status: InternshipStatus): string {
    return this.i18n.labels().internshipStatus[status];
  }
  protected statusTone(status: InternshipStatus) {
    return INTERNSHIP_STATUS_TONES[status];
  }
  protected formatDate = (value: string | null | undefined) => this.i18n.formatDate(value);
  private async load(): Promise<void> {
    try {
      this.internships.set(await firstValueFrom(this.api.list()));
    } catch (error) {
      this.error.set(normalizeApiError(error).message);
    } finally {
      this.loading.set(false);
    }
  }
}
