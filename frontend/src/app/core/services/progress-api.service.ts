import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import type { Observable } from 'rxjs';
import type {
  ProgressCreatePayload,
  ProgressRejectionPayload,
  ProgressStage,
  ProgressSubmission,
  ProgressValidationPayload,
} from '../../shared/models/api.models';

/** Endpoints de suivi de progression (étudiant / enseignant). */
@Injectable({ providedIn: 'root' })
export class ProgressApi {
  private readonly http = inject(HttpClient);

  list(internshipId: number, stage?: ProgressStage | null): Observable<ProgressSubmission[]> {
    let params = new HttpParams();
    if (stage) {
      params = params.set('stage', stage);
    }
    return this.http.get<ProgressSubmission[]>(
      `/api/internships/${internshipId}/progress-submissions`,
      { params },
    );
  }

  latest(internshipId: number, stage: ProgressStage): Observable<ProgressSubmission> {
    return this.http.get<ProgressSubmission>(
      `/api/internships/${internshipId}/progress-submissions/latest`,
      { params: new HttpParams().set('stage', stage) },
    );
  }

  get(submissionId: number): Observable<ProgressSubmission> {
    return this.http.get<ProgressSubmission>(`/api/progress-submissions/${submissionId}`);
  }

  submit(internshipId: number, payload: ProgressCreatePayload): Observable<ProgressSubmission> {
    return this.http.post<ProgressSubmission>(
      `/api/internships/${internshipId}/progress-submissions`,
      payload,
    );
  }

  validate(
    submissionId: number,
    payload: ProgressValidationPayload,
  ): Observable<ProgressSubmission> {
    return this.http.post<ProgressSubmission>(
      `/api/progress-submissions/${submissionId}/validate`,
      payload,
    );
  }

  reject(submissionId: number, payload: ProgressRejectionPayload): Observable<ProgressSubmission> {
    return this.http.post<ProgressSubmission>(
      `/api/progress-submissions/${submissionId}/reject`,
      payload,
    );
  }
}
