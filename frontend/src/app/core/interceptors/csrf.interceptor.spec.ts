import { TestBed } from '@angular/core/testing';
import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { provideHttpClientTesting, HttpTestingController } from '@angular/common/http/testing';
import { firstValueFrom } from 'rxjs';
import { CsrfService } from '../auth/csrf.service';
import { credentialsInterceptor } from './credentials.interceptor';
import { csrfInterceptor } from './csrf.interceptor';

describe('CSRF interceptor', () => {
  let http: HttpClient;
  let controller: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        CsrfService,
        provideHttpClient(withInterceptors([credentialsInterceptor, csrfInterceptor])),
        provideHttpClientTesting(),
      ],
    });
    http = TestBed.inject(HttpClient);
    controller = TestBed.inject(HttpTestingController);
  });

  afterEach(() => controller.verify());

  it('fetches a CSRF token before a write and sends it with the session credentials', async () => {
    const result = firstValueFrom(http.post('/api/admin/students', { firstName: 'Ada' }));
    const csrfRequest = controller.expectOne('/api/auth/csrf');
    expect(csrfRequest.request.method).toBe('GET');
    expect(csrfRequest.request.withCredentials).toBe(true);
    csrfRequest.flush({ token: 'csrf-token', headerName: 'X-XSRF-TOKEN' });

    const writeRequest = controller.expectOne('/api/admin/students');
    expect(writeRequest.request.method).toBe('POST');
    expect(writeRequest.request.headers.get('X-XSRF-TOKEN')).toBe('csrf-token');
    expect(writeRequest.request.withCredentials).toBe(true);
    writeRequest.flush({ id: 1 });
    await result;
  });
});
