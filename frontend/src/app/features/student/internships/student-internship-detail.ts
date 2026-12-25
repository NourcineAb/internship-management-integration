import { Component, computed, inject, signal } from '@angular/core';
import { FormArray, FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { InternshipApi } from '../../../core/services/internship-api.service';
import { ObservationApi } from '../../../core/services/observation-api.service';
import { ProgressApi } from '../../../core/services/progress-api.service';
import { ToastService } from '../../../core/services/toast.service';
import { Badge } from '../../../shared/components/badge/badge';
import { Icon } from '../../../shared/components/icon/icon';
import { Loading } from '../../../shared/components/loading/loading';
import { PageHeader } from '../../../shared/components/page-header/page-header';
import { normalizeApiError } from '../../../shared/models/api-error';
import type {
  DeliverableType,
  Internship,
  InternshipStatus,
  Observation,
  ObservationType,
  ProgressCreatePayload,
  ProgressSubmission,
} from '../../../shared/models/api.models';
import { I18nService } from '../../../core/i18n/i18n.service';
import {
  INTERNSHIP_STATUS_TONES,
  PROGRESS_STATUS_TONES,
} from '../../../shared/models/labels';

@Component({
  selector: 'app-student-internship-detail',
  imports: [ReactiveFormsModule, RouterLink, Badge, Icon, Loading, PageHeader],
  template: `
    @if (loading()) {
      <app-loading />
    } @else if (internship(); as item) {
      <app-page-header
        [title]="item.title"
        [subtitle]="t().subtitle"
      >
        <div class="row row--center">
          @if (item.status === 'DRAFT') {
            <a
              class="btn btn--ghost btn--sm"
              [routerLink]="['/student/internships', item.id, 'edit']"
            >
              <app-icon name="edit" /> {{ t().editDraft }}
            </a>
            <button
              class="btn btn--primary btn--sm"
              type="button"
              (click)="submit()"
              [disabled]="submitting()"
            >
              @if (submitting()) {
                <span class="spinner" aria-hidden="true"></span>
                {{ t().submitting }}
              } @else {
                {{ t().submit }}
              }
            </button>
          }
          <a class="btn btn--ghost btn--sm" routerLink="/student/internships"
            ><app-icon name="back" /> {{ t().backToList }}</a
          >
        </div>
      </app-page-header>
      @if (error()) {
        <div class="alert alert--error" role="alert">
          <app-icon name="warning" />
          <div class="alert__body">{{ error() }}</div>
        </div>
      }
      <section class="card">
        <div class="card__head">
          <h2 class="card__title">{{ t().infosTitle }}</h2>
          <app-badge [label]="statusLabel(item.status)" [tone]="statusTone(item.status)" />
        </div>
        <div class="card__body">
          <dl class="kv">
            <div>
              <dt class="kv__label">{{ t().kv.company }}</dt>
              <dd class="kv__value">{{ item.companyName ?? '—' }}</dd>
            </div>
            <div>
              <dt class="kv__label">{{ t().kv.supervisor }}</dt>
              <dd class="kv__value">{{ item.teacherFirstName }} {{ item.teacherLastName }}</dd>
            </div>
            <div>
              <dt class="kv__label">{{ t().kv.period }}</dt>
              <dd class="kv__value">
                {{ formatDate(item.startDate) }} – {{ formatDate(item.endDate) }}
              </dd>
            </div>
            <div>
              <dt class="kv__label">{{ t().kv.typeLocation }}</dt>
              <dd class="kv__value">
                {{ typeLabel(item.type) }} · {{ locationLabel(item.location) }}
              </dd>
            </div>
            <div>
              <dt class="kv__label">{{ t().kv.specialty }}</dt>
              <dd class="kv__value">{{ item.specialtyName ?? '—' }}</dd>
            </div>
            <div>
              <dt class="kv__label">{{ t().kv.description }}</dt>
              <dd class="kv__value">{{ item.description || '—' }}</dd>
            </div>
          </dl>
        </div>
      </section>

      <section class="section">
        <div class="section__head">
          <h2 class="section__title">{{ t().progressTitle }}</h2>
          <button
            class="btn btn--primary btn--sm"
            type="button"
            (click)="showProgressForm.update((value) => !value)"
          >
            {{ t().declareProgress }}
          </button>
        </div>
        @if (showProgressForm()) {
          <section class="card section">
            <div class="card__head"><h3 class="card__title">{{ t().newDeclaration }}</h3></div>
            <div class="card__body">
              <form class="form" [formGroup]="progressForm" (ngSubmit)="submitProgress()">
                <div class="grid grid--2">
                  <div class="field">
                    <label class="field__label" for="stage">{{ t().stage }}</label
                    ><select class="select" id="stage" formControlName="stage">
                      @for (stage of stages; track stage) {
                        <option [value]="stage">{{ stageLabel(stage) }}</option>
                      }
                    </select>
                  </div>
                  <div class="field">
                    <label class="field__label" for="percentage">{{ t().percentage }}</label
                    ><input
                      class="input"
                      id="percentage"
                      type="number"
                      min="0"
                      max="100"
                      formControlName="progressPercentage"
                    />
                  </div>
                  <div class="field">
                    <label class="field__label" for="reportedAt">{{ t().reportedAt }}</label
                    ><input
                      class="input"
                      id="reportedAt"
                      type="date"
                      formControlName="reportedAt"
                    />
                  </div>
                </div>
                <div class="field">
                  <label class="field__label" for="summary">{{ t().summary }}</label
                  ><textarea class="textarea" id="summary" formControlName="summary"></textarea>
                </div>
                <div formArrayName="deliverables" class="stack">
                  <div class="section__head">
                    <h3 class="section__title">{{ t().deliverablesTitle }}</h3>
                    <button class="btn btn--ghost btn--sm" type="button" (click)="addDeliverable()">
                      {{ t().addLink }}</button>
                  </div>
                  @for (deliverable of deliverables.controls; track $index; let i = $index) {
                    <div class="grid grid--3" [formGroupName]="i">
                      <div class="field">
                        <label class="field__label" [for]="'deliverable-type-' + i">{{ t().type }}</label
                        ><select
                          class="select"
                          [id]="'deliverable-type-' + i"
                          formControlName="type"
                        >
                          @for (type of deliverableTypes; track type) {
                            <option [value]="type">{{ deliverableTypeLabel(type) }}</option>
                          }
                        </select>
                      </div>
                      <div class="field">
                        <label class="field__label" [for]="'deliverable-title-' + i">{{ t().title }}</label
                        ><input
                          class="input"
                          [id]="'deliverable-title-' + i"
                          formControlName="title"
                        />
                      </div>
                      <div class="field">
                        <label class="field__label" [for]="'deliverable-url-' + i">{{ t().url }}</label>
                        <div class="row">
                          <input
                            class="input"
                            [id]="'deliverable-url-' + i"
                            type="url"
                            formControlName="url"
                          />
                          @if (i > 0) {
                            <button
                              class="btn btn--danger btn--sm"
                              type="button"
                              (click)="removeDeliverable(i)"
                              aria-label="{{ t().removeLinkAria }}"
                            >
                              ×
                            </button>
                          }
                        </div>
                      </div>
                    </div>
                  }
                </div>
                <div class="row">
                  <button class="btn btn--primary" type="submit" [disabled]="busy()">
                    {{ t().submitDeclaration }}</button
                  ><button
                    class="btn btn--ghost"
                    type="button"
                    (click)="showProgressForm.set(false)"
                  >
                    {{ t().cancel }}
                  </button>
                </div>
              </form>
            </div>
          </section>
        }
        @if (submissions().length === 0) {
          <div class="card card__body muted">{{ t().noProgress }}</div>
        } @else {
          <div class="grid grid--2">
            @for (submission of submissions(); track submission.id) {
              <article class="card">
                <div class="card__head">
                  <h3 class="card__title">
                    {{ stageLabel(submission.stage) }} · {{ t().attempt }} {{ submission.attemptNumber }}
                  </h3>
                  <app-badge
                    [label]="progressStatusLabel(submission.status)"
                    [tone]="progressTone(submission.status)"
                  />
                </div>
                <div class="card__body stack">
                  <p>{{ submission.summary || t().noSummary }}</p>
                  @if (submission.progressPercentage !== null) {
                    <span class="muted"
                      >{{ submission.progressPercentage }} % · {{ t().declaredOn }}
                      {{ formatDate(submission.reportedAt) }}</span
                    >
                  }
                  @if (submission.validatorComment) {
                    <div class="alert alert--info">{{ submission.validatorComment }}</div>
                  }
                  @if (submission.rejectionReason) {
                    <div class="alert alert--error">{{ submission.rejectionReason }}</div>
                  }
                  @for (deliverable of submission.deliverables; track deliverable.id) {
                    <a [href]="deliverable.url" target="_blank" rel="noopener noreferrer"
                      >{{ deliverable.title }} · {{ deliverableTypeLabel(deliverable.type) }} ↗</a
                    >
                  }
                </div>
              </article>
            }
          </div>
        }
      </section>

      <section class="section">
        <div class="section__head"><h2 class="section__title">{{ t().observationsTitle }}</h2></div>
        @if (observations().length === 0) {
          <div class="card card__body muted">{{ t().noObservations }}</div>
        } @else {
          <div class="stack">
            @for (observation of observations(); track observation.id) {
              <article class="obs">
                <div class="obs__head">
                  <strong class="obs__author">{{ observationTypeLabel(observation.type) }}</strong
                  ><span class="obs__date">{{ formatDateTime(observation.createdAt) }}</span>
                </div>
                <p class="obs__content">{{ observation.content }}</p>
              </article>
            }
          </div>
        }
      </section>
    } @else {
      <div class="alert alert--error">{{ t().notFound }}</div>
    }
  `,
})
export class StudentInternshipDetail {
  private readonly internshipApi = inject(InternshipApi);
  private readonly progressApi = inject(ProgressApi);
  private readonly observationApi = inject(ObservationApi);
  private readonly route = inject(ActivatedRoute);
  private readonly toast = inject(ToastService);
  private readonly fb = inject(FormBuilder);
  private readonly i18n = inject(I18nService);
  private readonly id = Number(this.route.snapshot.paramMap.get('id'));
  protected readonly t = computed(() => this.i18n.msgs().page.studentInternshipDetail);
  protected readonly l = computed(() => this.i18n.labels());
  protected readonly loading = signal(true);
  protected readonly busy = signal(false);
  protected readonly submitting = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly internship = signal<Internship | null>(null);
  protected readonly submissions = signal<ProgressSubmission[]>([]);
  protected readonly observations = signal<Observation[]>([]);
  protected readonly showProgressForm = signal(false);
  protected readonly stages: ProgressCreatePayload['stage'][] = ['INITIAL', 'MIDTERM', 'FINAL'];
  protected readonly deliverableTypes: DeliverableType[] = [
    'CONTRACT',
    'REPORT',
    'TIMESHEET',
    'EVALUATION_FORM',
    'OTHER',
  ];
  protected readonly progressForm = this.fb.nonNullable.group({
    stage: this.fb.nonNullable.control<ProgressCreatePayload['stage']>(
      'INITIAL',
      Validators.required,
    ),
    summary: [''],
    progressPercentage: [null as number | null, [Validators.min(0), Validators.max(100)]],
    reportedAt: [''],
    deliverables: this.fb.array([this.createDeliverable()]),
  });
  protected get deliverables(): FormArray {
    return this.progressForm.controls.deliverables;
  }

  constructor() {
    void this.load();
  }
  protected statusLabel(status: InternshipStatus): string {
    return this.l().internshipStatus[status];
  }
  protected statusTone(status: InternshipStatus) {
    return INTERNSHIP_STATUS_TONES[status];
  }
  protected typeLabel(type: Internship['type']): string {
    return this.l().internshipType[type];
  }
  protected locationLabel(location: Internship['location']): string {
    return this.l().internshipLocation[location];
  }
  protected stageLabel = (stage: ProgressCreatePayload['stage']): string =>
    this.l().progressStage[stage];
  protected progressStatusLabel = (status: ProgressSubmission['status']): string =>
    this.l().progressStatus[status];
  protected progressTone = (status: ProgressSubmission['status']) => PROGRESS_STATUS_TONES[status];
  protected deliverableTypeLabel = (type: DeliverableType): string =>
    this.l().deliverableType[type];
  protected observationTypeLabel = (type: ObservationType): string =>
    this.l().observationType[type];
  protected formatDate = (value: string | null | undefined) => this.i18n.formatDate(value);
  protected formatDateTime = (value: string | null | undefined) => this.i18n.formatDateTime(value);
  protected addDeliverable(): void {
    this.deliverables.push(this.createDeliverable());
  }
  protected removeDeliverable(index: number): void {
    if (this.deliverables.length > 1) this.deliverables.removeAt(index);
  }

  protected async submit(): Promise<void> {
    const current = this.internship();
    if (!current || current.status !== 'DRAFT' || this.submitting()) {
      return;
    }
    this.submitting.set(true);
    this.error.set(null);
    try {
      const updated = await firstValueFrom(this.internshipApi.submit(current.id));
      this.internship.set(updated);
      this.toast.success(this.t().submittedToast);
    } catch (error) {
      this.error.set(normalizeApiError(error).message);
    } finally {
      this.submitting.set(false);
    }
  }

  protected async submitProgress(): Promise<void> {
    if (this.progressForm.invalid) {
      this.progressForm.markAllAsTouched();
      return;
    }
    const raw = this.progressForm.getRawValue();
    const deliverables = raw.deliverables.map((item) => ({
      type: item.type,
      title: item.title.trim(),
      url: item.url.trim(),
    }));
    if (deliverables.some((item) => !item.title || !this.isHttpUrl(item.url))) {
      this.error.set(this.t().deliverableInvalid);
      return;
    }
    this.busy.set(true);
    this.error.set(null);
    try {
      await firstValueFrom(
        this.progressApi.submit(this.id, {
          stage: raw.stage,
          summary: raw.summary.trim() || null,
          progressPercentage: raw.progressPercentage,
          reportedAt: raw.reportedAt || null,
          deliverables,
        }),
      );
      this.toast.success(this.t().progressSubmittedToast);
      this.progressForm.reset({
        stage: 'INITIAL',
        summary: '',
        progressPercentage: null,
        reportedAt: '',
      });
      while (this.deliverables.length > 1) this.deliverables.removeAt(this.deliverables.length - 1);
      this.deliverables.at(0)?.reset({ type: 'OTHER', title: '', url: '' });
      this.showProgressForm.set(false);
      await this.load();
    } catch (error) {
      this.error.set(normalizeApiError(error).message);
    } finally {
      this.busy.set(false);
    }
  }

  private createDeliverable() {
    return this.fb.nonNullable.group({
      type: this.fb.nonNullable.control<DeliverableType>('OTHER', Validators.required),
      title: ['', Validators.required],
      url: ['', [Validators.required, Validators.pattern(/^https?:\/\/.+/i)]],
    });
  }
  private isHttpUrl(value: string): boolean {
    try {
      const url = new URL(value);
      return url.protocol === 'http:' || url.protocol === 'https:';
    } catch {
      return false;
    }
  }
  private async load(): Promise<void> {
    this.loading.set(true);
    this.error.set(null);
    try {
      const [internship, submissions, observations] = await Promise.all([
        firstValueFrom(this.internshipApi.get(this.id)),
        firstValueFrom(this.progressApi.list(this.id)),
        firstValueFrom(this.observationApi.supervisorObservations(this.id)),
      ]);
      this.internship.set(internship);
      this.submissions.set(submissions);
      this.observations.set(observations);
    } catch (error) {
      this.error.set(normalizeApiError(error).message);
    } finally {
      this.loading.set(false);
    }
  }
}
