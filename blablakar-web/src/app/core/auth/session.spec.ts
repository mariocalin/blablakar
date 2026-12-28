import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { provideApi } from '../../../generated/api/provide-api';
import { authInterceptor } from './auth-interceptor';
import { Session } from './session';

describe('Session', () => {
  let requests: HttpTestingController;
  let http: HttpClient;
  let session: Session;

  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting(),
        provideApi(''),
      ],
    });
    requests = TestBed.inject(HttpTestingController);
    http = TestBed.inject(HttpClient);
    session = TestBed.inject(Session);
  });

  afterEach(() => requests.verify());

  async function logIn(): Promise<void> {
    const login = firstValueFrom(session.logIn('jane@mail.com', 'contraseña€'));
    const request = requests.expectOne('/api/token');
    expect(request.request.headers.get('Authorization')).toBe(
      'Basic amFuZUBtYWlsLmNvbTpjb250cmFzZcOxYeKCrA==',
    );
    request.flush({ access_token: 'a-token', token_type: 'Bearer', expires_in: 3600 });
    await login;
  }

  it('sends the token to the API after the login', async () => {
    await logIn();

    http.get('/api/v1/user').subscribe();

    const { headers } = requests.expectOne('/api/v1/user').request;
    expect(headers.get('Authorization')).toBe('Bearer a-token');
    expect(session.isLoggedIn()).toBe(true);
  });

  it('keeps the user logged in when the page reloads', async () => {
    await logIn();

    const reloaded = TestBed.runInInjectionContext(() => new Session());

    expect(reloaded.token()).toBe('a-token');
    expect(reloaded.isLoggedIn()).toBe(true);
  });

  it('never sends the token to another origin', async () => {
    await logIn();

    http.get('https://example.com/api/v1/user').subscribe();

    const { headers } = requests.expectOne('https://example.com/api/v1/user').request;
    expect(headers.has('Authorization')).toBe(false);
  });

  it('forgets the token and opens the login page when the API rejects it', async () => {
    await logIn();
    const navigate = vi.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);

    http.get('/api/v1/user').subscribe({ error: () => undefined });
    requests.expectOne('/api/v1/user').flush(null, { status: 401, statusText: 'Unauthorized' });

    expect(session.isLoggedIn()).toBe(false);
    expect(sessionStorage.length).toBe(0);
    expect(navigate).toHaveBeenCalledWith(['/login'], { queryParams: { returnTo: '/' } });
  });

  it('does not open the login page when the credentials are wrong', () => {
    const navigate = vi.spyOn(TestBed.inject(Router), 'navigate');
    const failed = vi.fn();

    session.logIn('jane@mail.com', 'wrong').subscribe({ error: failed });
    requests.expectOne('/api/token').flush(null, { status: 401, statusText: 'Unauthorized' });

    expect(failed).toHaveBeenCalledOnce();
    expect(navigate).not.toHaveBeenCalled();
  });
});
