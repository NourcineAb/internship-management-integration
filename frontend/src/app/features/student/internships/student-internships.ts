import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { InternshipApi } from '../../../core/services/internship-api.service';
import { Badge } from '../../../shared/components/badge/badge';
import { EmptyState } from '../../../shared/components/empty-state/empty-state';
import { Icon } from '../../../shared/components/icon/icon';
import { Loading } from '../../../shared/components/loading/loading';
import { PageHeader } from '../../../shared/components/page-header/page-header';
import { normalizeApiError } from '../../../shared/models/api-error';
import type { Internship, InternshipStatus } from '../../../shared/models/api.models';
import { I18nService } from '../../../core/i18n/i18n.service';
import { INTERNSHIP_STATUS_TONES } from '../../../shared/models/labels';

@Component({
  selector: 'app-student-internships',
  imports: [RouterLink, Badge, EmptyState, Icon, Loading, PageHeader],
  template: `
    <app-page-header [title]="t().title" [subtitle]="t().subtitle">
      <a class="btn btn--primary btn--sm" routerLink="/student/internships/new">
        <app-icon name="plus" /> {{ t().addButton }}
      </a>
    </app-page-header>
    @if (error()) {
      <div class="alert alert--error" role="alert">
        <app-icon name="warning" />
        <div class="alert__body">{{ error() }}</div>
      </div>
    }
    <div class="toolbar">
      <div class="search">
        <app-icon name="search" /><input
          class="input"
          type="search"
          placeholder="{{ t().searchPlaceholder }}"
          aria-label="{{ t().searchAriaLabel }}"
          [value]="query()"
          (input)="query.set(inputValue($event))"
        />
      </div>
      <select
        class="select"
        aria-label="{{ t().filterAriaLabel }}"
        [value]="statusFilter()"
        (change)="statusFilter.set(inputValue($event))"
      >
        <option value="">{{ t().allPromotionsHint }}</option>
        @for (status of statuses; track status) {
          <option [value]="status">{{ statusLabel(status) }}</option>
        }</select
      ><span class="chip">{{ filtered().length }} {{ t().countLabel }}</span>
    </div>
    @if (loading()) {
      <app-loading />
    } @else if (internships().length === 0) {
      <app-empty-state
        icon="work"
        [title]="t().noInternships"
        [text]="t().recentEmptyText"
      />
    } @else {
      <section class="card">
        <div class="table-wrap">
          <table class="table">
            <thead>
              <tr>
                <th>{{ t().table.internship }}</th>
                <th>{{ t().table.company }}</th>
                <th>{{ t().table.supervisor }}</th>
                <th>{{ t().table.period }}</th>
                <th>{{ t().table.status }}</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              @for (item of filtered(); track item.id) {
                <tr>
                  <td>
                    <a class="cell-title" [routerLink]="['/student/internships', item.id]">{{
                      item.title
                    }}</a>
                    <div class="cell-sub">{{ item.specialtyName ?? t().noSpecialty }}</div>
                  </td>
                  <td>{{ item.companyName ?? '—' }}</td>
                  <td>{{ item.teacherFirstName }} {{ item.teacherLastName }}</td>
                  <td class="nowrap small">
                    {{ formatDate(item.startDate) }} – {{ formatDate(item.endDate) }}
                  </td>
                  <td>
                    <app-badge
                      [label]="statusLabel(item.status)"
                      [tone]="statusTone(item.status)"
                    />
                  </td>
                  <td>
                    <div class="row row--center">
                      <a
                        class="btn btn--ghost btn--sm"
                        [routerLink]="['/student/internships', item.id]"
                        >{{ t().table.view }}</a
                      >
                      @if (item.status === 'DRAFT') {
                        <a
                          class="btn btn--primary btn--sm"
                          [routerLink]="['/student/internships', item.id, 'edit']"
                          >{{ t().table.edit }}</a
                        >
                      }
                    </div>
                  </td>
                </tr>
              } @empty {
                <tr>
                  <td colspan="6" class="muted">{{ t().noMatch }}</td>
                </tr>
              }
            </tbody>
          </table>
        </div>
      </section>
    }
  `,
})
export class StudentInternships {
  private readonly api = inject(InternshipApi);
  private readonly i18n = inject(I18nService);
  protected readonly t = computed(() => this.i18n.msgs().page.studentInternshipList);
  protected readonly l = computed(() => this.i18n.labels());
  protected readonly loading = signal(true);
  protected readonly error = signal<string | null>(null);
  protected readonly internships = signal<Internship[]>([]);
  protected readonly query = signal('');
  protected readonly statusFilter = signal('');
  protected readonly statuses = Object.keys(this.l().internshipStatus) as InternshipStatus[];
  protected readonly filtered = computed(() => {
    const term = this.query().trim().toLocaleLowerCase('fr');
    return this.internships().filter(
      (item) =>
        (!this.statusFilter() || item.status === this.statusFilter()) &&
        (!term || `${item.title} ${item.companyName ?? ''}`.toLocaleLowerCase('fr').includes(term)),
    );
  });
  constructor() {
    void this.load();
  }
  protected inputValue(event: Event): string {
    return (event.target as HTMLInputElement | HTMLSelectElement).value;
  }
  protected statusLabel(status: InternshipStatus): string {
    return this.l().internshipStatus[status];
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
