import { HttpContext } from '@angular/common/http';
import { computed, inject, Service, signal } from '@angular/core';
import { map, Observable, tap } from 'rxjs';
import { AuthenticationService } from '../../../generated/api/api/authentication.service';
import { CREDENTIALS } from './credentials';

const TOKEN_KEY = 'blablakar.token';

/** The only place that reads and writes the token. It lasts until the user closes the tab. */
@Service()
export class Session {
  private readonly authentication = inject(AuthenticationService);
  private readonly currentToken = signal(sessionStorage.getItem(TOKEN_KEY));

  readonly token = this.currentToken.asReadonly();
  readonly isLoggedIn = computed(() => this.currentToken() !== null);

  logIn(email: string, password: string): Observable<void> {
    const context = new HttpContext().set(CREDENTIALS, { email, password });
    return this.authentication.createToken('body', false, { context }).pipe(
      tap(({ access_token }) => this.start(access_token)),
      map(() => undefined),
    );
  }

  logOut(): void {
    sessionStorage.removeItem(TOKEN_KEY);
    this.currentToken.set(null);
  }

  private start(token: string): void {
    sessionStorage.setItem(TOKEN_KEY, token);
    this.currentToken.set(token);
  }
}
