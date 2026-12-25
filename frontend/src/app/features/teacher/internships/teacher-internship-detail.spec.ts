import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { ActivatedRoute, convertToParamMap, provideRouter } from '@angular/router';
import { ToastService } from '../../../core/services/toast.service';
import type {
  Internship,
  Meeting,
  Observation,
  ProgressSubmission,
} from '../../../shared/models/api.models';
import { TeacherInternshipDetail } from './teacher-internship-detail';

const internship: Internship = {
  id: 7,
  title: 'Stage suivi',
  description: 'Description',
  startDate: '2026-02-01',
  endDate: '2026-06-30',
  status: 'IN_PROGRESS',
  type: 'PFE',
  location: 'COMPANY',
  studentId: 42,
  specialtyId: null,
  specialtyCode: null,
  specialtyName: null,
  specialtyAcademicYear: null,
  companyId: 5,
  companyName: 'Acme',
  companyRegistrationNumber: 'RC-5',
  supervisionId: 55,
  teacherId: 9,
  teacherFirstName: 'Ada',
  teacherLastName: 'Lovelace',
  teacherEmail: 'ada@example.test',
  industrialSupervisorId: 11,
  industrialSupervisorName: 'Grace Hopper',
  industrialSupervisorEmail: 'grace@example.test',
  createdAt: '2026-01-10T08:00:00Z',
  updatedAt: '2026-01-10T08:00:00Z',
};

const submission: ProgressSubmission = {
  id: 11,
  internshipId: 7,
  stage: 'INITIAL',
  attemptNumber: 1,
  status: 'SUBMITTED',
  summary: 'Premier jalon',
  progressPercentage: 25,
  reportedAt: '2026-03-01',
  submittedAt: '2026-03-01T10:00:00Z',
  submittedById: 42,
  decidedById: null,
  decidedAt: null,
  validatorComment: null,
  rejectionReason: null,
  deliverables: [
    {
      id: 1,
      type: 'REPORT',
      title: 'Rapport initial',
      url: 'https://example.test/rapport.pdf',
      progressSubmissionId: 11,
      submittedAt: '2026-03-01T10:00:00Z',
    },
  ],
};

const meeting: Meeting = {
  id: 21,
  internshipId: 7,
  organizerId: 9,
  organizerFirstName: 'Ada',
  organizerLastName: 'Lovelace',
  organizerEmail: 'ada@example.test',
  scheduledAt: '2026-03-10T09:00:00',
  durationMinutes: 30,
  mode: 'VIDEO',
  locationOrLink: 'https://meet.example.test/abc',
  agenda: 'Point d’étape',
  status: 'PLANNED',
  createdAt: '2026-03-01T10:00:00Z',
  updatedAt: '2026-03-01T10:00:00Z',
};

const observation: Observation = {
  id: 31,
  internshipId: 7,
  meetingId: null,
  authorId: 9,
  authorFirstName: 'Ada',
  authorLastName: 'Lovelace',
  type: 'RECOMMENDATION',
  content: 'Continuez ainsi',
  createdAt: '2026-03-02T10:00:00Z',
};

type TeacherDetailAccess = {
  meetingForm: { setValue: (value: Record<string, unknown>) => void };
  observationForm: { setValue: (value: Record<string, unknown>) => void };
  rejectionForm: { setValue: (value: Record<string, unknown>) => void };
  saveMeeting: () => Promise<void>;
  cancelMeeting: (value: Meeting) => Promise<void>;
  editMeeting: (value: Meeting) => void;
  addObservation: () => Promise<void>;
  validate: (value: ProgressSubmission) => Promise<void>;
  reject: (value: ProgressSubmission) => Promise<void>;
  error: () => string | null;
};

describe('TeacherInternshipDetail', () => {
  let controller: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [TeacherInternshipDetail],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([]),
        {
          provide: ToastService,
          useValue: { success: vi.fn(), error: vi.fn(), info: vi.fn(), warning: vi.fn() },
        },
        {
          provide: ActivatedRoute,
          useValue: { snapshot: { paramMap: convertToParamMap({ id: '7' }) } },
        },
      ],
    });
    controller = TestBed.inject(HttpTestingController);
  });

  afterEach(() => controller.verify());

  function flushLoad(
    progress: ProgressSubmission[] = [submission],
    meetings: Meeting[] = [meeting],
    observations: Observation[] = [observation],
  ) {
    controller.expectOne('/api/internships/7').flush(internship);
    controller.expectOne('/api/internships/7/meetings').flush(meetings);
    controller.expectOne('/api/internships/7/supervisor-observations').flush(observations);
    controller.expectOne('/api/internships/7/progress-submissions').flush(progress);
  }

  async function settle() {
    await Promise.resolve();
    await Promise.resolve();
  }

  async function render() {
    const fixture = TestBed.createComponent(TeacherInternshipDetail);
    fixture.detectChanges();
    flushLoad();
    await fixture.whenStable();
    await Promise.resolve();
    await Promise.resolve();
    fixture.detectChanges();
    return fixture;
  }

  it('affiche le stage, la progression, les rendez-vous et les observations', async () => {
    const fixture = await render();
    const html = fixture.nativeElement as HTMLElement;
    expect(html.textContent).toContain('Stage suivi');
    expect(html.textContent).toContain('Premier jalon');
    expect(html.textContent).toContain('Rapport initial');
    expect(html.textContent).toContain('Point d’étape');
    expect(html.textContent).toContain('Continuez ainsi');
  });

  it('valide une déclaration de progression puis recharge les données', async () => {
    const fixture = await render();
    const component = fixture.componentInstance as unknown as TeacherDetailAccess;

    const action = component.validate(submission);
    const request = controller.expectOne('/api/progress-submissions/11/validate');
    expect(request.request.method).toBe('POST');
    request.flush({ ...submission, status: 'VALIDATED' });
    await settle();
    flushLoad([{ ...submission, status: 'VALIDATED' }]);
    await action;

    expect(TestBed.inject(ToastService).success).toHaveBeenCalled();
  });

  it('refuse un rejet sans motif puis envoie le rejet motivé', async () => {
    const fixture = await render();
    const component = fixture.componentInstance as unknown as TeacherDetailAccess;

    await component.reject(submission);
    controller.expectNone('/api/progress-submissions/11/reject');

    component.rejectionForm.setValue({
      rejectionReason: 'Livrable incomplet',
      validatorComment: '',
    });
    const action = component.reject(submission);
    const request = controller.expectOne('/api/progress-submissions/11/reject');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({
      rejectionReason: 'Livrable incomplet',
      validatorComment: null,
    });
    request.flush({ ...submission, status: 'REJECTED', rejectionReason: 'Livrable incomplet' });
    await settle();
    flushLoad([], [meeting], [observation]);
    await action;

    expect(TestBed.inject(ToastService).success).toHaveBeenCalled();
  });

  it('planifie un rendez-vous puis l’annule', async () => {
    const fixture = await render();
    const component = fixture.componentInstance as unknown as TeacherDetailAccess;

    component.meetingForm.setValue({
      scheduledAt: '2026-04-01T10:00',
      durationMinutes: 45,
      mode: 'IN_PERSON',
      locationOrLink: 'Bureau 12',
      agenda: 'Revue',
    });
    const createAction = component.saveMeeting();
    const createRequest = controller.expectOne('/api/internships/7/meetings');
    expect(createRequest.request.method).toBe('POST');
    expect(createRequest.request.body).toEqual({
      scheduledAt: '2026-04-01T10:00',
      durationMinutes: 45,
      mode: 'IN_PERSON',
      locationOrLink: 'Bureau 12',
      agenda: 'Revue',
    });
    const created = { ...meeting, id: 22, scheduledAt: '2026-04-01T10:00', status: 'PLANNED' as const };
    createRequest.flush(created);
    await settle();
    flushLoad([submission], [meeting, created], [observation]);
    await createAction;

    const cancelAction = component.cancelMeeting(created);
    const cancelRequest = controller.expectOne('/api/meetings/22/cancel');
    expect(cancelRequest.request.method).toBe('POST');
    cancelRequest.flush({ ...created, status: 'CANCELLED' });
    await settle();
    flushLoad([submission], [meeting], [observation]);
    await cancelAction;

    expect(TestBed.inject(ToastService).success).toHaveBeenCalledTimes(2);
  });

  it('modifie un rendez-vous existant avec le PUT existant', async () => {
    const fixture = await render();
    const component = fixture.componentInstance as unknown as TeacherDetailAccess;

    component.editMeeting(meeting);
    fixture.detectChanges();
    component.meetingForm.setValue({
      scheduledAt: '2026-03-12T14:30',
      durationMinutes: 60,
      mode: 'PHONE',
      locationOrLink: '',
      agenda: 'Suivi téléphonique',
    });
    const action = component.saveMeeting();
    const request = controller.expectOne('/api/meetings/21');
    expect(request.request.method).toBe('PUT');
    expect(request.request.body).toEqual({
      scheduledAt: '2026-03-12T14:30',
      durationMinutes: 60,
      mode: 'PHONE',
      locationOrLink: null,
      agenda: 'Suivi téléphonique',
    });
    request.flush({ ...meeting, status: 'PLANNED' });
    await settle();
    flushLoad();
    await action;

    expect(TestBed.inject(ToastService).success).toHaveBeenCalled();
  });

  it('publie une observation de l’encadrant', async () => {
    const fixture = await render();
    const component = fixture.componentInstance as unknown as TeacherDetailAccess;

    component.observationForm.setValue({ type: 'FEEDBACK', content: 'Bon rythme' });
    const action = component.addObservation();
    const request = controller.expectOne('/api/internships/7/supervisor-observations');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({ type: 'FEEDBACK', content: 'Bon rythme' });
    request.flush({ ...observation, id: 32, type: 'FEEDBACK', content: 'Bon rythme' });
    await settle();
    flushLoad([submission], [meeting], [observation, { ...observation, id: 32, content: 'Bon rythme' }]);
    await action;

    expect(TestBed.inject(ToastService).success).toHaveBeenCalled();
  });
});
