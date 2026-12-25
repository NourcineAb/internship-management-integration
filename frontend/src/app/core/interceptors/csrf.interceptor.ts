import type { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { switchMap } from 'rxjs';
import { CsrfService } from '../auth/csrf.service';

const UNSAFE_METHODS = new Set(['POST', 'PUT', 'PATCH', 'DELETE']);

/**
 * Avant toute écriture /api, obtient le jeton CSRF (GET /api/auth/csrf) puis
 * l'envoie dans X-XSRF-TOKEN. Le cookie XSRF-TOKEN correspondant est transmis
 * automatiquement par le navigateur : c'est la protection double-submit
 * conservée de la Phase 1. Aucune requête d'écriture n'est exemptée.
 */
export const csrfInterceptor: HttpInterceptorFn = (request, next) => {
  if (!UNSAFE_METHODS.has(request.method.toUpperCase()) || !request.url.startsWith('/api/')) {
    return next(request);
  }
  return inject(CsrfService)
    .ensure()
    .pipe(
      switchMap((token) =>
        next(request.clone({ setHeaders: { [token.headerName]: token.token } })),
      ),
    );
};
