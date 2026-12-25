import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import type { Observable } from 'rxjs';
import type {
  Observation,
  ObservationPayload,
} from '../../shared/models/api.models';

/** Observations et recommandations de l'encadrant (lecture étudiant incluse). */
@Injectable({ providedIn: 'root' })
export class ObservationApi {
  private readonly http = inject(HttpClient);

  supervisorObservations(internshipId: number): Observable<Observation[]> {
    return this.http.get<Observation[]>(
      `/api/internships/${internshipId}/supervisor-observations`,
    );
  }

  createSupervisorObservation(
    internshipId: number,
    payload: ObservationPayload,
  ): Observable<Observation> {
    return this.http.post<Observation>(
      `/api/internships/${internshipId}/supervisor-observations`,
      payload,
    );
  }

  industrialObservations(internshipId: number): Observable<Observation[]> {
    return this.http.get<Observation[]>(
      `/api/internships/${internshipId}/industrial-observations`,
    );
  }
}
