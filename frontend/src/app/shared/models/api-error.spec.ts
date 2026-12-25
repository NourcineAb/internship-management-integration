import { HttpErrorResponse } from '@angular/common/http';
import { normalizeApiError } from './api-error';

describe('normalizeApiError', () => {
  it('explains unauthorized, forbidden and conflicting requests in French', () => {
    expect(normalizeApiError(new HttpErrorResponse({ status: 401 })).message).toContain(
      'Session expirée',
    );
    const forbidden = normalizeApiError(
      new HttpErrorResponse({ status: 403, error: { message: 'Access denied' } }),
    ).message;
    expect(forbidden).toContain('Accès refusé');
    expect(forbidden).toContain('CSRF');
    expect(
      normalizeApiError(
        new HttpErrorResponse({
          status: 409,
          error: { message: 'A duplicate assignment exists.' },
        }),
      ).message,
    ).toContain('Conflit : A duplicate assignment exists.');
  });
});
