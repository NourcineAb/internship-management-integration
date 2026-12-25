import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import type { Observable } from 'rxjs';
import type { AssignedStudent } from '../../shared/models/api.models';

/** Espace /api/teacher de l'enseignant encadrant connecté. */
@Injectable({ providedIn: 'root' })
export class TeacherApi {
  private readonly http = inject(HttpClient);

  assignedStudents(academicYear?: number | null): Observable<AssignedStudent[]> {
    let params = new HttpParams();
    if (academicYear != null) {
      params = params.set('academicYear', academicYear);
    }
    return this.http.get<AssignedStudent[]>('/api/teacher/students', { params });
  }
}
