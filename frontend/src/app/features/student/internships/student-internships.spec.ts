import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import type { Internship } from '../../../shared/models/api.models';
import { StudentInternships } from './student-internships';

const draft: Internship = {
  id: 7,
  title: 'Stage démo',
  description: null,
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

describe('StudentInternships — navigation de création et modification', () => {
  let controller: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [StudentInternships],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([]),
      ],
    });
    controller = TestBed.inject(HttpTestingController);
  });

  afterEach(() => controller.verify());

  it('expose la déclaration de stage et la modification des brouillons', async () => {
    const fixture = TestBed.createComponent(StudentInternships);
    fixture.detectChanges();
    controller.expectOne('/api/internships').flush([draft]);
    await fixture.whenStable();
    fixture.detectChanges();

    const html = fixture.nativeElement as HTMLElement;
    const links = Array.from(html.querySelectorAll('a')).map((link) =>
      link.getAttribute('href'),
    );
    expect(links).toContain('/student/internships/new');
    expect(links).toContain('/student/internships/7/edit');
    expect(html.textContent).toContain('Déclarer un stage');
  });
});
