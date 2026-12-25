import { Component, computed, inject, signal } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { TeacherApi } from '../../../core/services/teacher-api.service';
import { I18nService } from '../../../core/i18n/i18n.service';
import { EmptyState } from '../../../shared/components/empty-state/empty-state';
import { Icon } from '../../../shared/components/icon/icon';
import { Loading } from '../../../shared/components/loading/loading';
import { PageHeader } from '../../../shared/components/page-header/page-header';
import { normalizeApiError } from '../../../shared/models/api-error';
import type { AssignedStudent } from '../../../shared/models/api.models';

@Component({
  selector: 'app-teacher-students',
  imports: [EmptyState, Icon, Loading, PageHeader],
  template: `
    <app-page-header [title]="t().title" [subtitle]="t().subtitle" />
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
          [placeholder]="t().searchPlaceholder"
          [attr.aria-label]="t().searchAriaLabel"
          [value]="query()"
          (input)="query.set(inputValue($event))"
        />
      </div>
      <label class="field"
        ><span class="field__label">{{ t().yearLabel }}</span
        ><input class="input" type="number" [value]="year()" (input)="setYear($event)"
      /></label>
      <button class="btn btn--ghost btn--sm" type="button" (click)="load()">{{ t().apply }}</button>
      <span class="chip">{{ filtered().length }} {{ t().countLabel }}</span>
    </div>
    @if (loading()) {
      <app-loading />
    } @else if (students().length === 0) {
      <app-empty-state
        icon="users"
        [title]="t().emptyTitle"
        [text]="t().emptyText"
      />
    } @else {
      <section class="card">
        <div class="table-wrap">
          <table class="table">
            <thead>
              <tr>
                <th>{{ t().table.student }}</th>
                <th>{{ t().table.number }}</th>
                <th>{{ t().table.program }}</th>
                <th>{{ t().table.yearOfStudy }}</th>
                <th>{{ t().table.academicYear }}</th>
              </tr>
            </thead>
            <tbody>
              @for (student of filtered(); track student.id) {
                <tr>
                  <td>
                    <div class="cell-title">{{ student.firstName }} {{ student.lastName }}</div>
                    <div class="cell-sub">{{ student.studentNumber }}</div>
                  </td>
                  <td class="mono">{{ student.studentNumber }}</td>
                  <td>{{ student.program ?? '—' }}</td>
                  <td>{{ student.yearOfStudy ?? '—' }}</td>
                  <td>{{ student.academicYear }}</td>
                </tr>
              } @empty {
                <tr>
                  <td colspan="5" class="muted">{{ t().noMatch }}</td>
                </tr>
              }
            </tbody>
          </table>
        </div>
      </section>
    }
  `,
})
export class TeacherStudents {
  private readonly api = inject(TeacherApi);
  private readonly i18n = inject(I18nService);
  protected readonly t = computed(() => this.i18n.msgs().page.teacherStudents);
  protected readonly loading = signal(true);
  protected readonly error = signal<string | null>(null);
  protected readonly students = signal<AssignedStudent[]>([]);
  protected readonly query = signal('');
  protected readonly year = signal<number | null>(null);
  protected readonly filtered = computed(() => {
    const term = this.query().trim().toLocaleLowerCase(this.i18n.lang());
    return this.students().filter((student) =>
      `${student.firstName} ${student.lastName} ${student.studentNumber} ${student.program ?? ''}`
        .toLocaleLowerCase(this.i18n.lang())
        .includes(term),
    );
  });

  constructor() {
    void this.load();
  }
  protected inputValue(event: Event): string {
    return (event.target as HTMLInputElement).value;
  }
  protected setYear(event: Event): void {
    const value = this.inputValue(event);
    this.year.set(value ? Number(value) : null);
  }
  protected async load(): Promise<void> {
    this.loading.set(true);
    this.error.set(null);
    try {
      this.students.set(await firstValueFrom(this.api.assignedStudents(this.year())));
    } catch (error) {
      this.error.set(normalizeApiError(error).message);
    } finally {
      this.loading.set(false);
    }
  }
}
