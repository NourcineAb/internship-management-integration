import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { ActivatedRoute, provideRouter, convertToParamMap } from '@angular/router';
import { ToastService } from '../../../core/services/toast.service';
import type {
  Internship,
  Observation,
  ProgressSubmission,
} from '../../../shared/models/api.models';
import { StudentInternshipDetail } from './student-internship-detail';

const draft: Internship = {
  id: 7,
  title: 'Stage démo',
  description: 'Description',
  startDate: '2026-02-01',
  endDate: '2026-06-30',
  status: 'DRAFT',
  type: 'PFA',
  location: 'UNIVERSITY',
  studentId: 42,
  specialtyId: 3,
  specialtyCode: 'INFO',
  specialtyName: 'Informatique',
  specialtyAcademicYear: 2026,
  companyId: null,
  companyName: null,
  companyRegistrationNumber: null,
  supervisionId: 55,
  teacherId: 9,
  teacherFirstName: 'Ada',
  teacherLastName: 'Lovelace',
  teacherEmail: 'ada@example.test',
  industrialSupervisorId: null,
  industrialSupervisorName: null,
  industrialSupervisorEmail: null,
  createdAt: '2026-01-10T08:00:00Z',
  updatedAt: '2026-01-10T08:00:00Z',
};

const submitted: Internship = { ...draft, status: 'SUBMITTED' };
const inProgress: Internship = { ...draft, status: 'IN_PROGRESS' };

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
      title: 'Rapport final',
      url: 'https://example.test/rapport.pdf',
      progressSubmissionId: 11,
      submittedAt: '2026-03-01T10:00:00Z',
    },
  ],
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

type StudentDetailAccess = {
  progressForm: {
    invalid: boolean;
    controls: {
      summary: { setValue: (value: string) => void };
      progressPercentage: { setValue: (value: number | null) => void };
      reportedAt: { setValue: (value: string) => void };
    };
    getRawValue: () => {
      deliverables: { type: string; title: string; url: string }[];
    };
  };
  deliverables: { at: (index: number) => { setValue: (value: Record<string, string>) => void } };
  submitProgress: () => Promise<void>;
  error: () => string | null;
};

function findButton(html: HTMLElement, label: string): HTMLButtonElement | undefined {
  return Array.from(html.querySelectorAll('button')).find((button) =>
    button.textContent?.includes(label),
  ) as HTMLButtonElement | undefined;
}

async function settle(): Promise<void> {
  await Promise.resolve();
  await Promise.resolve();
}

describe('StudentInternshipDetail — soumission du stage', () => {
  let controller: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [StudentInternshipDetail],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([]),
        {
          provide: ToastService,
          useValue: { success: vi.fn(), error: vi.fn(), info: vi.fn() },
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

  async function render(
    internship: Internship,
    submissions: ProgressSubmission[] = [],
    observations: Observation[] = [],
  ) {
    const fixture = TestBed.createComponent(StudentInternshipDetail);
    fixture.detectChanges();
    controller.expectOne('/api/internships/7').flush(internship);
    controller.expectOne('/api/internships/7/progress-submissions').flush(submissions);
    controller.expectOne('/api/internships/7/supervisor-observations').flush(observations);
    await fixture.whenStable();
    await Promise.resolve();
    await Promise.resolve();
    fixture.detectChanges();
    return fixture;
  }

  it('soumet le brouillon, met à jour le statut et bloque une seconde soumission', async () => {
    const fixture = await render(draft);
    const html = fixture.nativeElement as HTMLElement;
    const submitButton = findButton(html, 'Soumettre le stage');
    expect(submitButton).toBeTruthy();

    submitButton?.click();
    fixture.detectChanges();
    expect(findButton(html, 'Soumission…')?.disabled).toBe(true);

    const request = controller.expectOne('/api/internships/7/submit');
    expect(request.request.method).toBe('POST');
    request.flush(submitted);
    await fixture.whenStable();
    fixture.detectChanges();

    expect(html.textContent).toContain('Soumis');
    expect(findButton(html, 'Soumettre le stage')).toBeUndefined();

    const component = fixture.componentInstance as unknown as { submit: () => Promise<void> };
    await component.submit();
    controller.expectNone('/api/internships/7/submit');
    expect(TestBed.inject(ToastService).success).toHaveBeenCalled();
  });

  it('affiche les déclarations, les livrables et les observations de l’encadrant', async () => {
    const fixture = await render(inProgress, [submission], [observation]);
    const html = fixture.nativeElement as HTMLElement;
    expect(html.textContent).toContain('Premier jalon');
    expect(html.textContent).toContain('Rapport final');
    expect(html.textContent).toContain('Continuez ainsi');
  });

  it('envoie une déclaration de progression valide vers l’API', async () => {
    const fixture = await render(inProgress);
    const component = fixture.componentInstance as unknown as StudentDetailAccess;

    component.progressForm.controls.summary.setValue('Point mi-parcours');
    component.progressForm.controls.progressPercentage.setValue(50);
    component.progressForm.controls.reportedAt.setValue('2026-03-15');
    component.deliverables.at(0).setValue({
      type: 'REPORT',
      title: 'Rapport mi-parcours',
      url: 'https://example.test/mid.pdf',
    });

    const action = component.submitProgress();
    const request = controller.expectOne('/api/internships/7/progress-submissions');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({
      stage: 'INITIAL',
      summary: 'Point mi-parcours',
      progressPercentage: 50,
      reportedAt: '2026-03-15',
      deliverables: [
        {
          type: 'REPORT',
          title: 'Rapport mi-parcours',
          url: 'https://example.test/mid.pdf',
        },
      ],
    });
    request.flush({ ...submission, summary: 'Point mi-parcours' });
    await settle();
    controller.expectOne('/api/internships/7').flush(inProgress);
    controller.expectOne('/api/internships/7/progress-submissions').flush([submission]);
    controller.expectOne('/api/internships/7/supervisor-observations').flush([]);
    await action;

    expect(TestBed.inject(ToastService).success).toHaveBeenCalled();
  });

  it('refuse une URL de livrable non http(s) avant l’appel API', async () => {
    const fixture = await render(inProgress);
    const component = fixture.componentInstance as unknown as StudentDetailAccess;

    component.deliverables.at(0).setValue({
      type: 'OTHER',
      title: 'Lien invalide',
      url: 'ftp://example.test/file',
    });

    await component.submitProgress();
    controller.expectNone('/api/internships/7/progress-submissions');
    expect(component.progressForm.invalid).toBe(true);
    expect(TestBed.inject(ToastService).success).not.toHaveBeenCalled();
  });
});
