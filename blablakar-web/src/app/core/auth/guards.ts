import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { Session } from './session';

/** Sends the user to the login page, which comes back to the page that they asked for. */
export const loggedInGuard: CanActivateFn = (_route, state) =>
  inject(Session).isLoggedIn() ||
  inject(Router).createUrlTree(['/login'], { queryParams: { returnTo: state.url } });

/** The login and the register pages have no use for a user who is logged in. */
export const loggedOutGuard: CanActivateFn = () =>
  !inject(Session).isLoggedIn() || inject(Router).createUrlTree(['/vehicles']);
