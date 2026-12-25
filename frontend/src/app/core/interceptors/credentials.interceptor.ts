import type { HttpInterceptorFn } from '@angular/common/http';

/**
 * Les appels /api sont same-origin (proxy en développement, même origine en
 * production) : le cookie de session du navigateur doit accompagner la requête.
 */
export const credentialsInterceptor: HttpInterceptorFn = (request, next) =>
  request.url.startsWith('/api/') ? next(request.clone({ withCredentials: true })) : next(request);
