import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import type { FormGroup } from '@angular/forms';
import { ActivatedRoute, Router, provideRouter, convertToParamMap } from '@angular/router';
import { AuthService } from '../../../core/auth/auth.service';
import { ToastService } from '../../../core/services/toast.service';
import { I18nService } from '../../../core/i18n/i18n.service';
import { UiPrefs } from '../../../core/ui/ui-prefs';
import type {
  Company,
  Internship,
  SupervisionAssignmentOption,
} from '../../../shared/models/api.models';
import { StudentInternshipForm } from './student-internship-form';

const company: Company = {
  id: 5,
  name: 'Acme',
  registrationNumber: 'RC-5',
  country: 'Tunisie',
  addressLine1: null,
  addressLine2: null,
  postalCode: null,
  city: 'Tunis',
  contactFirstName: null,
  contactLastName: null,
  contactEmail: null,
  contactPhone: null,
  createdAt: '2026-01-01T08:00:00Z',
  updatedAt: '2026-01-01T08:00:00Z',
};

const supervisionOption: SupervisionAssignmentOption = {
  id: 55,
  teacherId: 9,
  teacherFirstName: 'Ada',
  teacherLastName: 'Lovelace',
  academicYear: 2026,
};

const draft: Internship = {
  id: 7,
  title: 'Stage démo',
  description: 'Description initiale',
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

function internshipFixture(overrides: Partial<Internship> = {}): Internship {
  return { ...draft, ...overrides };
}

describe('StudentInternshipForm', () => {
  let controller: HttpTestingController;
  let routeStub: { snapshot: { paramMap: ReturnType<typeof convertToParamMap> } };

  beforeEach(() => {
    routeStub = { snapshot: { paramMap: convertToParamMap({}) } };
    TestBed.configureTestingModule({
      imports: [StudentInternshipForm],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([]),
        { provide: AuthService, useValue: { user: () => ({ userId: 42 }) } },
        {
          provide: ToastService,
          useValue: { success: vi.fn(), error: vi.fn(), info: vi.fn() },
        },
        { provide: ActivatedRoute, useValue: routeStub },
        I18nService,
        UiPrefs,
      ],
    });
  });

  function setup(id?: number) {
    // Le stub est muté avant la création du composant : aucun override de provider n'est nécessaire.
    routeStub.snapshot.paramMap = convertToParamMap(id == null ? {} : { id: String(id) });
    controller = TestBed.inject(HttpTestingController);
    const router = TestBed.inject(Router);
    vi.spyOn(router, 'navigate').mockResolvedValue(true);
    const fixture = TestBed.createComponent(StudentInternshipForm);
    fixture.detectChanges();
    return { fixture, router, toast: TestBed.inject(ToastService) };
  }

  function componentOf(fixture: ReturnType<typeof setup>['fixture']): {
    form: FormGroup;
    submit: () => Promise<void>;
  } {
    return fixture.componentInstance as unknown as {
      form: FormGroup;
      submit: () => Promise<void>;
    };
  }

  async function flushCatalog(fixture: ReturnType<typeof setup>['fixture']): Promise<void> {
    controller.expectOne('/api/companies').flush([company]);
    controller.expectOne('/api/student/supervision-assignments').flush([supervisionOption]);
    await fixture.whenStable();
    await Promise.resolve();
    await Promise.resolve();
    fixture.detectChanges();
  }

  afterEach(() => {
    try {
      controller?.verify();
    } finally {
      TestBed.resetTestingModule();
      vi.restoreAllMocks();
    }
  });

  const validCreateValue = {
    title: 'Stage démo',
    description: 'Exemple de création',
    startDate: '2026-02-01',
    endDate: '2026-06-30',
    type: 'PFA' as const,
    location: 'UNIVERSITY' as const,
    companyId: null,
    supervisionId: 55,
    industrialSupervisorId: null,
  };

  it('affiche le formulaire et son état de chargement', async () => {
    const { fixture } = setup();
    const html = fixture.nativeElement as HTMLElement;
    expect(html.querySelector('app-loading')).toBeTruthy();
    expect(html.textContent).toContain('Déclarer un stage · Étudiant');

    await flushCatalog(fixture);

    expect(html.querySelector('app-loading')).toBeNull();
    expect(html.querySelector('#title')).toBeTruthy();
    expect(html.querySelector('#supervisionId')).toBeTruthy();
  });

  it('bloque la création lorsque les champs et la matrice sont invalides', async () => {
    const { fixture } = setup();
    await flushCatalog(fixture);
    const component = componentOf(fixture);
    component.form.patchValue({
      title: '',
      description: '',
      startDate: '2026-11-01',
      endDate: '2026-01-01',
      type: 'PFA',
      location: 'COMPANY',
      companyId: null,
      supervisionId: null,
      industrialSupervisorId: null,
    });

    await component.submit();
    fixture.detectChanges();

    const text = (fixture.nativeElement as HTMLElement).textContent ?? '';
    expect(text).toContain('Le titre du stage est obligatoire.');
    expect(text).toContain('La date de fin ne peut pas être antérieure à la date de début.');
    expect(text).toContain('Sélectionnez une entreprise.');
    expect(text).toContain('Sélectionnez un tuteur industriel.');
    controller.expectNone('/api/internships');
  });

  it('crée un brouillon puis redirige vers son détail', async () => {
    const { fixture, router, toast } = setup();
    await flushCatalog(fixture);
    const component = componentOf(fixture);
    component.form.patchValue(validCreateValue);

    const pending = component.submit();
    fixture.detectChanges();
    const html = fixture.nativeElement as HTMLElement;
    const createButton = Array.from(html.querySelectorAll('button')).find((button) =>
      button.textContent?.includes('Créer le brouillon'),
    ) as HTMLButtonElement | undefined;
    expect(createButton?.disabled).toBe(true);

    const request = controller.expectOne('/api/internships');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({
      title: 'Stage démo',
      description: 'Exemple de création',
      startDate: '2026-02-01',
      endDate: '2026-06-30',
      type: 'PFA',
      location: 'UNIVERSITY',
      companyId: null,
      supervisionId: 55,
      industrialSupervisorId: null,
    });
    request.flush(internshipFixture({ id: 99 }));
    await pending;
    await fixture.whenStable();
    fixture.detectChanges();

    expect(router.navigate).toHaveBeenCalledWith(['/student/internships', 99]);
    expect(toast.success).toHaveBeenCalled();
  });

  it('affiche les champs entreprise uniquement pour COMPANY et efface les valeurs hors matrice', async () => {
    const { fixture } = setup();
    await flushCatalog(fixture);
    const html = fixture.nativeElement as HTMLElement;
    const component = componentOf(fixture);

    expect(html.querySelector('#companyId')).toBeNull();
    expect(html.querySelector('#industrialSupervisorId')).toBeNull();
    expect(html.querySelector('#supervisionId')).toBeTruthy();

    component.form.patchValue({ type: 'PFA', location: 'COMPANY', supervisionId: 55 });
    fixture.detectChanges();
    expect(html.querySelector('#companyId')).toBeTruthy();
    expect(html.querySelector('#industrialSupervisorId')).toBeTruthy();
    expect(component.form.getRawValue().supervisionId).toBe(55);

    component.form.patchValue({ companyId: 5 });
    fixture.detectChanges();
    controller.expectOne('/api/companies/5/industrial-supervisors').flush([]);
    await fixture.whenStable();
    expect(component.form.getRawValue().industrialSupervisorId).toBeNull();
    component.form.patchValue({ industrialSupervisorId: 12 });

    component.form.patchValue({ type: 'INITIAL' });
    fixture.detectChanges();
    expect(component.form.getRawValue().supervisionId).toBeNull();
    expect(html.querySelector('#supervisionId')).toBeNull();

    component.form.patchValue({ location: 'UNIVERSITY' });
    fixture.detectChanges();
    expect(component.form.getRawValue().companyId).toBeNull();
    expect(component.form.getRawValue().industrialSupervisorId).toBeNull();
    expect(html.querySelector('#companyId')).toBeNull();
  });

  it('modifie un stage DRAFT avec le PUT existant', async () => {
    const { fixture, router } = setup(7);
    controller.expectOne('/api/internships/7').flush(draft);
    await fixture.whenStable();
    fixture.detectChanges();

    const component = componentOf(fixture);
    expect(component.form.controls['type'].disabled).toBe(true);
    component.form.patchValue({
      title: 'Stage corrigé',
      description: 'Description corrigée',
      startDate: '2026-02-05',
    });

    const pending = component.submit();
    const request = controller.expectOne('/api/internships/7');
    expect(request.request.method).toBe('PUT');
    expect(request.request.body).toEqual({
      title: 'Stage corrigé',
      description: 'Description corrigée',
      startDate: '2026-02-05',
      endDate: '2026-06-30',
    });
    request.flush(internshipFixture({ title: 'Stage corrigé' }));
    await pending;
    await fixture.whenStable();

    expect(router.navigate).toHaveBeenCalledWith(['/student/internships', 7]);
  });

  it("bloque la modification d'un stage déjà soumis", async () => {
    const { fixture } = setup(7);
    controller.expectOne('/api/internships/7').flush(submitted);
    await fixture.whenStable();
    fixture.detectChanges();

    const component = componentOf(fixture);
    expect(component.form.disabled).toBe(true);
    expect((fixture.nativeElement as HTMLElement).textContent).toContain(
      "Ce stage n'est plus en brouillon : sa modification n'est pas autorisée.",
    );

    await component.submit();
    controller.expectNone('/api/internships/7');
  });

  it('affiche les erreurs API et libère l\'état de chargement', async () => {
    const { fixture } = setup();
    await flushCatalog(fixture);
    const component = componentOf(fixture);
    component.form.patchValue(validCreateValue);

    const pending = component.submit();
    controller
      .expectOne('/api/internships')
      .flush({ message: 'Affectation de spécialité invalide' }, { status: 400, statusText: 'Bad Request' });
    await pending;
    fixture.detectChanges();

    const html = fixture.nativeElement as HTMLElement;
    expect(html.textContent).toContain('Affectation de spécialité invalide');
    const submitButton = Array.from(html.querySelectorAll('button')).find((button) =>
      button.textContent?.includes('Créer le brouillon'),
    ) as HTMLButtonElement | undefined;
    expect(submitButton?.disabled).toBe(false);
  });
});