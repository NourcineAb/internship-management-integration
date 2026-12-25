import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import type { Observable } from 'rxjs';
import type {
  GlobalSearchCompanyHit,
  GlobalSearchInternshipHit,
  GlobalSearchStudentHit,
} from '../../shared/models/api.models';

export interface GlobalSearchResponse {
  query: string;
  internships: GlobalSearchInternshipHit[];
  students: GlobalSearchStudentHit[];
  companies: GlobalSearchCompanyHit[];
}

/**
 * Client for the backend global-search endpoint.
 *
 * <p>The backend scopes results to the caller's role, so the frontend only
 * renders and navigates the hits; it never re-queries or filters.
 */
@Injectable({ providedIn: 'root' })
export class GlobalSearchApi {
  private readonly http = inject(HttpClient);

  search(q: string): Observable<GlobalSearchResponse> {
    return this.http.get<GlobalSearchResponse>('/api/search', { params: { q } });
  }
}
