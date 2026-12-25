import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { I18nService } from '../../../core/i18n/i18n.service';
import { InternshipApi } from '../../../core/services/internship-api.service';
import { TeacherApi } from '../../../core/services/teacher-api.service';
import { Badge } from '../../../shared/components/badge/badge';
import { EmptyState } from '../../../shared/components/empty-state/empty-state';
import { Loading } from '../../../shared/components/loading/loading';
import { PageHeader } from '../../../shared/components/page-header/page-header';
import { normalizeApiError } from '../../../shared/models/api-error';
import type {
  AssignedStudent,
  Internship,
  InternshipStatus,
} from '../../../shared/models/api.models';
import { INTERNSHIP_STATUS_TONES } from '../../../shared/models/labels';

@Component({
  selector: 'app-teacher-dashboard',
  imports: [RouterLink, Badge, EmptyState, Loading, PageHeader],
  template: `
    <app-page-header [title]="t().title" [subtitle]="t().subtitle" />
    @if (error()) {
      <div class="alert alert--error" role="alert">{{ error() }}</div>
    }
    @if (loading()) {
      <app-loading />
    } @else {
      <div class="grid grid--stats">
        <div class="stat stat--accent">
          <span class="stat__label">{{ t().assignedStudents }}</span
          ><span class="stat__value">{{ students().length }}</span
          ><span class="stat__hint">{{ t().assignedStudentsHint }}</span>
        </div>
        <div class="stat">
          <span class="stat__label">{{ t().trackedInternships }}</span
          ><span class="stat__value">{{ internships().length }}</span
          ><span class="stat__hint">{{ t().trackedInternshipsHint }}</span>
        </div>
        <div class="stat">
          <span class="stat__label">{{ t().toReview }}</span
          ><span class="stat__value">{{ awaitingReview() }}</span
          ><span class="stat__hint">{{ t().toReviewHint }}</span>
        </div>
      </div>
      <section class="card section">
        <div class="card__head">
          <h2 class="card__title">{{ t().recentInternships }}</h2>
          <a class="link-btn" routerLink="/teacher/internships">{{ t().allInternships }}</a>
        </div>
        @if (recent().length === 0) {
          <app-empty-state icon="work" [title]="t().emptyInternshipsTitle" [text]="t().emptyInternshipsText" />
        } @else {
          <div class="table-wrap">
            <table class="table">
              <thead>
                <tr>
                  <th>{{ t().colInternship }}</th>
                  <th>{{ t().colCompany }}</th>
                  <th>{{ t().colStatus }}</th>
                  <th></th>
                </tr>
              </thead>
              <tbody>
                @for (item of recent(); track item.id) {
                  <tr>
                    <td>
                      <a class="cell-title" [routerLink]="['/teacher/internships', item.id]">{{
                        item.title
                      }}</a>
                      <div class="cell-sub">{{ t().studentFallback }} #{{ item.studentId }}</div>
                    </td>
                    <td>{{ item.companyName ?? '—' }}</td>
                    <td>
                      <app-badge
                        [label]="statusLabel(item.status)"
                        [tone]="statusTone(item.status)"
                      />
                    </td>
                    <td>
                      <a
                        class="btn btn--ghost btn--sm"
                        [routerLink]="['/teacher/internships', item.id]"
                        >{{ t().track }}</a
                      >
                    </td>
                  </tr>
                }
              </tbody>
            </table>
          </div>
        }
      </section>
      <section class="card section">
        <div class="card__head">
          <h2 class="card__title">{{ t().assignedStudents }}</h2>
          <a class="link-btn" routerLink="/teacher/students">{{ t().viewAll }}</a>
        </div>
        @if (students().length === 0) {
          <div class="card__body muted">{{ t().noAssignments }}</div>
        } @else {
          <div class="card__body row">
            @for (student of students().slice(0, 6); track student.id) {
              <span class="chip"
                >{{ student.firstName }} {{ student.lastName }} · {{ student.studentNumber }}</span
              >
            }
          </div>
        }
      </section>
    }
  `,
})
export class TeacherDashboard {
  private readonly teacherApi = inject(TeacherApi);
  private readonly internshipApi = inject(InternshipApi);
  private readonly i18n = inject(I18nService);
  protected readonly t = computed(() => this.i18n.msgs().page.teacherDashboard);
  protected readonly loading = signal(true);
  protected readonly error = signal<string | null>(null);
  protected readonly students = signal<AssignedStudent[]>([]);
  protected readonly internships = signal<Internship[]>([]);
  protected readonly awaitingReview = computed(
    () =>
      this.internships().filter(
        (item) => item.status === 'SUBMITTED' || item.status === 'IN_PROGRESS',
      ).length,
  );
  protected readonly recent = computed(() =>
    [...this.internships()].sort((a, b) => b.updatedAt.localeCompare(a.updatedAt)).slice(0, 5),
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

  private async load(): Promise<void> {
    try {
      const [students, internships] = await Promise.all([
        firstValueFrom(this.teacherApi.assignedStudents()),
        firstValueFrom(this.internshipApi.list()),
      ]);
      this.students.set(students);
      this.internships.set(internships);
    } catch (error) {
      this.error.set(normalizeApiError(error).message);
    } finally {
      this.loading.set(false);
    }
  }
}
