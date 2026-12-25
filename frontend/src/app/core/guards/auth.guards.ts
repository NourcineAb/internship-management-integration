import { inject } from '@angular/core';
import { Router, type CanActivateFn } from '@angular/router';
import { AuthService } from '../auth/auth.service';
import { ssrUrl } from '../config/public-urls';

/** Sends anonymous users to the single Spring form-login page. */
export const ssrLoginGuard: CanActivateFn = () => {
  window.location.assign(ssrUrl('/login'));
  return false;
};

/** Exige une session authentifiée ; mémorise l'URL demandée. */
export const authGuard: CanActivateFn = (_route, state) => {
  const auth = inject(AuthService);
  if (auth.isAuthenticated()) {
    return true;
  }
  const redirect = state.url && state.url !== '/' ? state.url : null;
  return inject(Router).createUrlTree(['/login'], {
    queryParams: redirect ? { redirect } : {},
  });
};

/** Tant que le mot de passe temporaire n'est pas changé, aucune page métier. */
export const passwordChangeGuard: CanActivateFn = () =>
  inject(AuthService).mustChangePassword()
    ? (window.location.assign(ssrUrl('/app/account/password')), false)
    : true;

/** Vérifie le rôle autorisé pour un espace et redirige si nécessaire. */
export const roleGuard =
  (roles: readonly string[]): CanActivateFn =>
  () => {
    const auth = inject(AuthService);
    const router = inject(Router);
    if (!auth.isAuthenticated()) {
      window.location.assign(ssrUrl('/login'));
      return false;
    }
    if (auth.mustChangePassword()) {
      window.location.assign(ssrUrl('/app/account/password'));
      return false;
    }
    const role = auth.user()?.role;
    return role && roles.includes(role) ? true : router.parseUrl('/forbidden');
  };

/** Redirige '/' vers l'espace du rôle connecté. */
export const homeRedirectGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  const router = inject(Router);
  if (!auth.isAuthenticated()) {
    window.location.assign(ssrUrl('/login'));
    return false;
  }
  const home = auth.mustChangePassword() ? '/app/account/password' : auth.homePath();
  if (home.startsWith('/app/')) {
    window.location.assign(ssrUrl(home));
    return false;
  }
  return router.parseUrl(home);
};
