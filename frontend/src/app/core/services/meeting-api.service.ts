import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import type { Observable } from 'rxjs';
import type { Meeting, MeetingPayload } from '../../shared/models/api.models';

/** Réunions de suivi : planification et gestion par l'enseignant encadrant. */
@Injectable({ providedIn: 'root' })
export class MeetingApi {
  private readonly http = inject(HttpClient);

  listByInternship(internshipId: number): Observable<Meeting[]> {
    return this.http.get<Meeting[]>(`/api/internships/${internshipId}/meetings`);
  }

  create(internshipId: number, payload: MeetingPayload): Observable<Meeting> {
    return this.http.post<Meeting>(`/api/internships/${internshipId}/meetings`, payload);
  }

  get(meetingId: number): Observable<Meeting> {
    return this.http.get<Meeting>(`/api/meetings/${meetingId}`);
  }

  update(meetingId: number, payload: MeetingPayload): Observable<Meeting> {
    return this.http.put<Meeting>(`/api/meetings/${meetingId}`, payload);
  }

  cancel(meetingId: number): Observable<Meeting> {
    return this.http.post<Meeting>(`/api/meetings/${meetingId}/cancel`, {});
  }
}
