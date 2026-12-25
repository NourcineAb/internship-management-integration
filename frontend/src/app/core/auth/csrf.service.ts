import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, finalize, of, shareReplay, tap } from 'rxjs';
import type { CsrfToken } from '../../shared/models/api.models';

/**
 * Jeton CSRF de la session, conservé uniquement en mémoire.
 * Le cookie XSRF-TOKEN reste géré par le navigateur ; ce service évite de
 * parser document.cookie et garantit qu'un jeton est obtenu avant toute
 * requête d'écriture.
 */
@Injectable({ providedIn: 'root' })
export class CsrfService {
  private readonly http = inject(HttpClient);
  private token: CsrfToken | null = null;
  private pending: Observable<CsrfToken> | null = null;

  ensure(): Observable<CsrfToken> {
    if (this.token) {
      return of(this.token);
    }
    if (!this.pending) {
      this.pending = this.http.get<CsrfToken>('/api/auth/csrf').pipe(
        tap((token) => (this.token = token)),
        finalize(() => (this.pending = null)),
        shareReplay({ bufferSize: 1, refCount: false }),
      );
    }
    return this.pending;
  }

  /** Après déconnexion, le backend supprime le cookie : le cache doit suivre. */
  reset(): void {
    this.token = null;
    this.pending = null;
  }
}
