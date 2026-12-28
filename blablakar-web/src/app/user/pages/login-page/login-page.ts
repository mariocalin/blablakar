import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, input, signal } from '@angular/core';
import { form, FormField, FormRoot, required } from '@angular/forms/signals';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { Router, RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { toApiFailure } from '../../../core/api/api-failure';
import { Session } from '../../../core/auth/session';
import { focusFirstError } from '../../../shared/form-errors';
import { Landscape } from '../../../shared/landscape/landscape';

@Component({
  imports: [
    FormField,
    FormRoot,
    Landscape,
    MatButtonModule,
    MatIconModule,
    MatInputModule,
    RouterLink,
  ],
  selector: 'app-login-page',
  templateUrl: './login-page.html',
})
export class LoginPage {
  private readonly session = inject(Session);
  private readonly router = inject(Router);

  /** The page that sent the user here, from the query string. */
  readonly returnTo = input<string>();
  /** In the query string when the user has just created the account, but could not log in. */
  readonly registered = input<string>();

  protected readonly failure = signal('');
  protected readonly loginForm = form(
    signal({ email: '', password: '' }),
    (path) => {
      required(path.email, { message: 'Enter your email' });
      required(path.password, { message: 'Enter your password' });
    },
    { submission: { action: () => this.logIn(), onInvalid: focusFirstError } },
  );

  private async logIn(): Promise<void> {
    this.failure.set('');
    const { email, password } = this.loginForm().value();
    try {
      await firstValueFrom(this.session.logIn(email.trim(), password));
      await this.router.navigateByUrl(this.returnTo() ?? '/vehicles');
    } catch (error) {
      this.failure.set(
        error instanceof HttpErrorResponse && error.status === 401
          ? 'The email or the password is wrong.'
          : toApiFailure(error).message,
      );
    }
  }
}
