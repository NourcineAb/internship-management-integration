import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import type { Observable } from 'rxjs';
import type { Company, CompanyPayload } from '../../shared/models/api.models';

/** Catalogue /api/companies : lecture pour tous les rôles, écriture admin. */
@Injectable({ providedIn: 'root' })
export class CompanyApi {
  private readonly http = inject(HttpClient);

  list(): Observable<Company[]> {
    return this.http.get<Company[]>('/api/companies');
  }

  get(id: number): Observable<Company> {
    return this.http.get<Company>(`/api/companies/${id}`);
  }

  create(payload: CompanyPayload): Observable<Company> {
    return this.http.post<Company>('/api/companies', payload);
  }

  update(id: number, payload: CompanyPayload): Observable<Company> {
    return this.http.put<Company>(`/api/companies/${id}`, payload);
  }
}
