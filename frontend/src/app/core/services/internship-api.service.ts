import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import type { Observable } from 'rxjs';
import type {
  IndustrialSupervisorOption,
  Internship,
  InternshipCreatePayload,
  InternshipStatusHistory,
  InternshipUpdatePayload,
  ReasonPayload,
  SupervisionAssignmentOption,
} from '../../shared/models/api.models';

/** Endpoints /api/internships réellement exposés par InternshipController. */
@Injectable({ providedIn: 'root' })
export class InternshipApi {
  private readonly http = inject(HttpClient);

  list(): Observable<Internship[]> {
    return this.http.get<Internship[]>('/api/internships');
  }

  get(id: number): Observable<Internship> {
    return this.http.get<Internship>(`/api/internships/${id}`);
  }

  /** Affectations d'encadrement académique de l'étudiant connecté. */
  listSupervisionOptions(): Observable<SupervisionAssignmentOption[]> {
    return this.http.get<SupervisionAssignmentOption[]>('/api/student/supervision-assignments');
  }

  /** Tuteurs industriels rattachés à une entreprise. */
  listIndustrialSupervisors(companyId: number): Observable<IndustrialSupervisorOption[]> {
    return this.http.get<IndustrialSupervisorOption[]>(
      `/api/companies/${companyId}/industrial-supervisors`,
    );
  }

  create(payload: InternshipCreatePayload): Observable<Internship> {
    return this.http.post<Internship>('/api/internships', payload);
  }

  submit(id: number): Observable<Internship> {
    return this.http.post<Internship>(`/api/internships/${id}/submit`, {});
  }

  history(id: number): Observable<InternshipStatusHistory[]> {
    return this.http.get<InternshipStatusHistory[]>(`/api/internships/${id}/status-history`);
  }

  update(id: number, payload: InternshipUpdatePayload): Observable<Internship> {
    return this.http.put<Internship>(`/api/internships/${id}`, payload);
  }

  reject(id: number, payload: ReasonPayload): Observable<Internship> {
    return this.http.post<Internship>(`/api/internships/${id}/reject`, payload);
  }

  validate(id: number): Observable<Internship> {
    return this.http.post<Internship>(`/api/internships/${id}/validate`, {});
  }

  start(id: number): Observable<Internship> {
    return this.http.post<Internship>(`/api/internships/${id}/start`, {});
  }

  complete(id: number): Observable<Internship> {
    return this.http.post<Internship>(`/api/internships/${id}/complete`, {});
  }

  cancel(id: number, payload: ReasonPayload): Observable<Internship> {
    return this.http.post<Internship>(`/api/internships/${id}/cancel`, payload);
  }
}
