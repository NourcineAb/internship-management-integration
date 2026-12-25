import { Component, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { InternshipApi } from '../../../core/services/internship-api.service';
import { MeetingApi } from '../../../core/services/meeting-api.service';
import { ObservationApi } from '../../../core/services/observation-api.service';
import { ProgressApi } from '../../../core/services/progress-api.service';
import { ToastService } from '../../../core/services/toast.service';
import { Badge } from '../../../shared/components/badge/badge';
import { Icon } from '../../../shared/components/icon/icon';
import { Loading } from '../../../shared/components/loading/loading';
import { PageHeader } from '../../../shared/components/page-header/page-header';
import { normalizeApiError } from '../../../shared/models/api-error';
import type {
  Internship,
  Meeting,
  MeetingMode,
  MeetingPayload,
  Observation,
  ObservationType,
  ProgressSubmission,
  InternshipStatus,
} from '../../../shared/models/api.models';
import { I18nService } from '../../../core/i18n/i18n.service';
import { INTERNSHIP_STATUS_TONES, PROGRESS_STATUS_TONES } from '../../../shared/models/labels';

@Component({
  selector: 'app-teacher-internship-detail',
  imports: [ReactiveFormsModule, RouterLink, Badge, Icon, Loading, PageHeader],
  template: `
    @if (loading()) {
      <app-loading />
    } @else if (internship(); as item) {
      <app-page-header
        [title]="item.title"
        [subtitle]="t().subtitle"
      >
        <a class="btn btn--ghost btn--sm" routerLink="/teacher/internships"
          ><app-icon name="back" /> {{ t().backToList }}</a
        >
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
              <dt class="kv__label">{{ t().kv.student }}</dt>
              <dd class="kv__value">#{{ item.studentId }}</dd>
            </div>
            <div>
              <dt class="kv__label">{{ t().kv.company }}</dt>
              <dd class="kv__value">{{ item.companyName ?? '—' }}</dd>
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
              <dt class="kv__label">{{ t().kv.description }}</dt>
              <dd class="kv__value">{{ item.description || '—' }}</dd>
            </div>
          </dl>
        </div>
      </section>

      <section class="section">
        <div class="section__head"><h2 class="section__title">{{ t().progressTitle }}</h2></div>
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
                    <p class="muted">
                      {{ t().progressDeclared }} : {{ submission.progressPercentage }} %
                    </p>
                  }
                  @if (submission.validatorComment) {
                    <p class="muted">{{ t().comment }} : {{ submission.validatorComment }}</p>
                  }
                  @if (submission.rejectionReason) {
                    <p class="error-text">{{ t().rejectionReason }} : {{ submission.rejectionReason }}</p>
                  }
                  @for (deliverable of submission.deliverables; track deliverable.id) {
                    <a [href]="deliverable.url" target="_blank" rel="noopener noreferrer"
                      >{{ deliverable.title }} ↗</a
                    >
                  }
                  @if (submission.status === 'SUBMITTED') {
                    <div class="row">
                      <button
                        class="btn btn--primary btn--sm"
                        type="button"
                        [disabled]="busy()"
                        (click)="validate(submission)"
                      >
                        {{ t().validate }}</button
                      ><button
                        class="btn btn--danger btn--sm"
                        type="button"
                        [disabled]="busy()"
                        (click)="rejectingId.set(submission.id)"
                      >
                        {{ t().reject }}
                      </button>
                    </div>
                  }
                  @if (rejectingId() === submission.id) {
                    <form class="form" [formGroup]="rejectionForm" (ngSubmit)="reject(submission)">
                      <div class="field">
                        <label class="field__label" [for]="'reason-' + submission.id"
                          >{{ t().rejectReasonLabel }}</label
                        ><textarea
                          class="textarea"
                          [id]="'reason-' + submission.id"
                          formControlName="rejectionReason"
                        ></textarea>
                      </div>
                      <div class="field">
                        <label class="field__label" [for]="'comment-' + submission.id"
                          >{{ t().rejectCommentLabel }}</label
                        ><textarea
                          class="textarea"
                          [id]="'comment-' + submission.id"
                          formControlName="validatorComment"
                        ></textarea>
                      </div>
                      <div class="row">
                        <button class="btn btn--danger btn--sm" type="submit" [disabled]="busy()">
                          {{ t().confirmReject }}</button
                        ><button
                          class="btn btn--ghost btn--sm"
                          type="button"
                          (click)="cancelReject()"
                        >
                          {{ t().cancel }}
                        </button>
                      </div>
                    </form>
                  }
                </div>
              </article>
            }
          </div>
        }
      </section>

      <section class="section">
        <div class="section__head">
          <h2 class="section__title">{{ t().meetingsTitle }}</h2>
          <button class="btn btn--primary btn--sm" type="button" (click)="startMeeting()">
            {{ t().planMeeting }}
          </button>
        </div>
        @if (showMeetingForm()) {
          <section class="card section">
            <div class="card__head">
              <h3 class="card__title">
                {{ editingMeetingId() ? t().editMeeting : t().newMeeting }}
              </h3>
            </div>
            <div class="card__body">
              <form class="form" [formGroup]="meetingForm" (ngSubmit)="saveMeeting()">
                <div class="grid grid--2">
                  <div class="field">
                    <label class="field__label" for="scheduledAt">{{ t().dateLabel }}</label
                    ><input
                      class="input"
                      id="scheduledAt"
                      type="datetime-local"
                      formControlName="scheduledAt"
                    />
                  </div>
                  <div class="field">
                    <label class="field__label" for="duration">{{ t().durationLabel }}</label
                    ><input
                      class="input"
                      id="duration"
                      type="number"
                      min="1"
                      formControlName="durationMinutes"
                    />
                  </div>
                  <div class="field">
                    <label class="field__label" for="mode">{{ t().mode }}</label
                    ><select class="select" id="mode" formControlName="mode">
                      @for (mode of meetingModes; track mode) {
                        <option [value]="mode">{{ meetingModeLabel(mode) }}</option>
                      }
                    </select>
                  </div>
                  <div class="field">
                    <label class="field__label" for="location">{{ t().location }}</label
                    ><input class="input" id="location" formControlName="locationOrLink" />
                  </div>
                </div>
                <div class="field">
                  <label class="field__label" for="agenda">{{ t().agenda }}</label
                  ><textarea class="textarea" id="agenda" formControlName="agenda"></textarea>
                </div>
                <div class="row">
                  <button class="btn btn--primary" type="submit" [disabled]="busy()">
                    {{ t().save }}</button
                  ><button class="btn btn--ghost" type="button" (click)="closeMeetingForm()">
                    {{ t().cancel }}
                  </button>
                </div>
              </form>
            </div>
          </section>
        }
        @if (meetings().length === 0) {
          <div class="card card__body muted">{{ t().noMeetings }}</div>
        } @else {
          <div class="grid grid--2">
            @for (meeting of meetings(); track meeting.id) {
              <article class="card">
                <div class="card__body stack">
                  <div class="row">
                    <strong>{{ formatDateTime(meeting.scheduledAt) }}</strong
                    ><span class="badge badge--neutral">{{
                      meetingStatusLabel(meeting.status)
                    }}</span>
                  </div>
                  <span class="muted"
                    >{{ meeting.durationMinutes }} {{ t().minutes }} · {{ meetingModeLabel(meeting.mode) }}</span
                  >
                  @if (meeting.locationOrLink) {
                    <span>{{ meeting.locationOrLink }}</span>
                  }
                  @if (meeting.agenda) {
                    <p>{{ meeting.agenda }}</p>
                  }
                  @if (meeting.status === 'PLANNED') {
                    <div class="row">
                      <button
                        class="btn btn--ghost btn--sm"
                        type="button"
                        (click)="editMeeting(meeting)"
                      >
                        {{ t().edit }}</button
                      ><button
                        class="btn btn--danger btn--sm"
                        type="button"
                        [disabled]="busy()"
                        (click)="cancelMeeting(meeting)"
                      >
                        {{ t().cancelMeeting }}
                      </button>
                    </div>
                  }
                </div>
              </article>
            }
          </div>
        }
      </section>

      <section class="section">
        <div class="section__head">
          <h2 class="section__title">{{ t().observationsTitle }}</h2>
          <button
            class="btn btn--primary btn--sm"
            type="button"
            (click)="showObservationForm.update((value) => !value)"
          >
            {{ t().addObservation }}
          </button>
        </div>
        @if (showObservationForm()) {
          <section class="card section">
            <div class="card__body">
              <form class="form" [formGroup]="observationForm" (ngSubmit)="addObservation()">
                <div class="field">
                  <label class="field__label" for="observationType">{{ t().type }}</label
                  ><select class="select" id="observationType" formControlName="type">
                    @for (type of observationTypes; track type) {
                      <option [value]="type">{{ observationTypeLabel(type) }}</option>
                    }
                  </select>
                </div>
                <div class="field">
                  <label class="field__label" for="observationContent">{{ t().content }}</label
                  ><textarea
                    class="textarea"
                    id="observationContent"
                    formControlName="content"
                  ></textarea>
                </div>
                <div class="row">
                  <button class="btn btn--primary" type="submit" [disabled]="busy()">{{ t().publish }}</button
                  ><button
                    class="btn btn--ghost"
                    type="button"
                    (click)="showObservationForm.set(false)"
                  >
                    {{ t().cancel }}
                  </button>
                </div>
              </form>
            </div>
          </section>
        }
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
export class TeacherInternshipDetail {
  private readonly internshipApi = inject(InternshipApi);
  private readonly meetingApi = inject(MeetingApi);
  private readonly observationApi = inject(ObservationApi);
  private readonly progressApi = inject(ProgressApi);
  private readonly route = inject(ActivatedRoute);
  private readonly toast = inject(ToastService);
  private readonly fb = inject(FormBuilder);
  private readonly i18n = inject(I18nService);
  private readonly id = Number(this.route.snapshot.paramMap.get('id'));
  protected readonly t = computed(() => this.i18n.msgs().page.teacherInternshipDetail);
  protected readonly l = computed(() => this.i18n.labels());

  protected readonly loading = signal(true);
  protected readonly busy = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly internship = signal<Internship | null>(null);
  protected readonly meetings = signal<Meeting[]>([]);
  protected readonly observations = signal<Observation[]>([]);
  protected readonly submissions = signal<ProgressSubmission[]>([]);
  protected readonly showMeetingForm = signal(false);
  protected readonly editingMeetingId = signal<number | null>(null);
  protected readonly showObservationForm = signal(false);
  protected readonly rejectingId = signal<number | null>(null);
  protected readonly meetingModes: MeetingMode[] = ['IN_PERSON', 'VIDEO', 'PHONE'];
  protected readonly observationTypes: ObservationType[] = [
    'OBSERVATION',
    'RECOMMENDATION',
    'FEEDBACK',
  ];
  protected readonly meetingForm = this.fb.nonNullable.group({
    scheduledAt: ['', Validators.required],
    durationMinutes: [30, [Validators.required, Validators.min(1)]],
    mode: this.fb.nonNullable.control<MeetingMode>('VIDEO', Validators.required),
    locationOrLink: [''],
    agenda: [''],
  });
  protected readonly observationForm = this.fb.nonNullable.group({
    type: this.fb.nonNullable.control<ObservationType>('OBSERVATION', Validators.required),
    content: ['', Validators.required],
  });
  protected readonly rejectionForm = this.fb.nonNullable.group({
    rejectionReason: ['', Validators.required],
    validatorComment: [''],
  });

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
  protected stageLabel = (stage: ProgressSubmission['stage']): string =>
    this.l().progressStage[stage];
  protected progressStatusLabel = (status: ProgressSubmission['status']): string =>
    this.l().progressStatus[status];
  protected progressTone = (status: ProgressSubmission['status']) => PROGRESS_STATUS_TONES[status];
  protected meetingModeLabel = (mode: MeetingMode): string => this.l().meetingMode[mode];
  protected meetingStatusLabel = (status: Meeting['status']): string =>
    this.l().meetingStatus[status];
  protected observationTypeLabel = (type: ObservationType): string =>
    this.l().observationType[type];
  protected formatDate = (value: string | null | undefined) => this.i18n.formatDate(value);
  protected formatDateTime = (value: string | null | undefined) => this.i18n.formatDateTime(value);

  protected startMeeting(): void {
    this.editingMeetingId.set(null);
    this.meetingForm.reset({
      scheduledAt: '',
      durationMinutes: 30,
      mode: 'VIDEO',
      locationOrLink: '',
      agenda: '',
    });
    this.showMeetingForm.set(true);
  }
  protected editMeeting(meeting: Meeting): void {
    this.editingMeetingId.set(meeting.id);
    this.meetingForm.reset({
      scheduledAt: meeting.scheduledAt.slice(0, 16),
      durationMinutes: meeting.durationMinutes,
      mode: meeting.mode,
      locationOrLink: meeting.locationOrLink ?? '',
      agenda: meeting.agenda ?? '',
    });
    this.showMeetingForm.set(true);
  }
  protected closeMeetingForm(): void {
    this.showMeetingForm.set(false);
    this.editingMeetingId.set(null);
  }
  protected async saveMeeting(): Promise<void> {
    if (this.meetingForm.invalid) {
      this.meetingForm.markAllAsTouched();
      return;
    }
    this.busy.set(true);
    try {
      const raw = this.meetingForm.getRawValue();
      const payload: MeetingPayload = {
        scheduledAt: raw.scheduledAt,
        durationMinutes: Number(raw.durationMinutes),
        mode: raw.mode,
        locationOrLink: raw.locationOrLink.trim() || null,
        agenda: raw.agenda.trim() || null,
      };
      const meetingId = this.editingMeetingId();
      if (meetingId === null) await firstValueFrom(this.meetingApi.create(this.id, payload));
      else await firstValueFrom(this.meetingApi.update(meetingId, payload));
      this.toast.success(
        meetingId === null ? this.t().meetingPlannedToast : this.t().meetingUpdatedToast,
      );
      this.closeMeetingForm();
      await this.load();
    } catch (error) {
      this.error.set(normalizeApiError(error).message);
    } finally {
      this.busy.set(false);
    }
  }
  protected async cancelMeeting(meeting: Meeting): Promise<void> {
    this.busy.set(true);
    try {
      await firstValueFrom(this.meetingApi.cancel(meeting.id));
      this.toast.success(this.t().meetingCancelledToast);
      await this.load();
    } catch (error) {
      this.error.set(normalizeApiError(error).message);
    } finally {
      this.busy.set(false);
    }
  }
  protected async addObservation(): Promise<void> {
    if (this.observationForm.invalid) {
      this.observationForm.markAllAsTouched();
      return;
    }
    this.busy.set(true);
    try {
      const payload = this.observationForm.getRawValue();
      await firstValueFrom(
        this.observationApi.createSupervisorObservation(this.id, {
          type: payload.type,
          content: payload.content.trim(),
        }),
      );
      this.observationForm.reset({ type: 'OBSERVATION', content: '' });
      this.showObservationForm.set(false);
      this.toast.success(this.t().observationAddedToast);
      await this.load();
    } catch (error) {
      this.error.set(normalizeApiError(error).message);
    } finally {
      this.busy.set(false);
    }
  }
  protected async validate(submission: ProgressSubmission): Promise<void> {
    this.busy.set(true);
    try {
      await firstValueFrom(this.progressApi.validate(submission.id, {}));
      this.toast.success(this.t().stepValidatedToast);
      await this.load();
    } catch (error) {
      this.error.set(normalizeApiError(error).message);
    } finally {
      this.busy.set(false);
    }
  }
  protected async reject(submission: ProgressSubmission): Promise<void> {
    if (this.rejectionForm.invalid) {
      this.rejectionForm.markAllAsTouched();
      return;
    }
    this.busy.set(true);
    try {
      const payload = this.rejectionForm.getRawValue();
      await firstValueFrom(
        this.progressApi.reject(submission.id, {
          rejectionReason: payload.rejectionReason.trim(),
          validatorComment: payload.validatorComment.trim() || null,
        }),
      );
      this.cancelReject();
      this.toast.success(this.t().stepRejectedToast);
      await this.load();
    } catch (error) {
      this.error.set(normalizeApiError(error).message);
    } finally {
      this.busy.set(false);
    }
  }
  protected cancelReject(): void {
    this.rejectingId.set(null);
    this.rejectionForm.reset({ rejectionReason: '', validatorComment: '' });
  }

  private async load(): Promise<void> {
    this.loading.set(true);
    this.error.set(null);
    try {
      const [internship, meetings, observations, submissions] = await Promise.all([
        firstValueFrom(this.internshipApi.get(this.id)),
        firstValueFrom(this.meetingApi.listByInternship(this.id)),
        firstValueFrom(this.observationApi.supervisorObservations(this.id)),
        firstValueFrom(this.progressApi.list(this.id)),
      ]);
      this.internship.set(internship);
      this.meetings.set(meetings);
      this.observations.set(observations);
      this.submissions.set(submissions);
    } catch (error) {
      this.error.set(normalizeApiError(error).message);
    } finally {
      this.loading.set(false);
    }
  }
}
