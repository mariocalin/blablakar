import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { tap } from 'rxjs';
import { CREDENTIALS, toBasicHeader } from './credentials';
import { Session } from './session';

/** Authenticates the requests to the API, and opens the login page when the token is not valid. */
export const authInterceptor: HttpInterceptorFn = (request, next) => {
  if (!request.url.startsWith('/api/')) {
    return next(request);
  }

  // The 401 of a login means that the email or the password is wrong, so the login page shows it
  const credentials = request.context.get(CREDENTIALS);
  if (credentials) {
    return next(request.clone({ setHeaders: { Authorization: toBasicHeader(credentials) } }));
  }

  const session = inject(Session);
  const router = inject(Router);
  const token = session.token();
  if (!token) {
    return next(request);
  }

  return next(request.clone({ setHeaders: { Authorization: `Bearer ${token}` } })).pipe(
    tap({
      error: (error: unknown) => {
        if (error instanceof HttpErrorResponse && error.status === 401) {
          session.logOut();
          void router.navigate(['/login'], { queryParams: { returnTo: router.url } });
        }
      },
    }),
  );
};
