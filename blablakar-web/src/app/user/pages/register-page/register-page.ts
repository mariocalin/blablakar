import { Component, inject, signal } from '@angular/core';
import {
  FieldTree,
  form,
  FormField,
  FormRoot,
  maxLength,
  minLength,
  pattern,
  required,
  validate,
  ValidationError,
} from '@angular/forms/signals';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { Router, RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { toApiFailure } from '../../../core/api/api-failure';
import { Session } from '../../../core/auth/session';
import { focusFirstError, toFieldErrors, toFormMessage } from '../../../shared/form-errors';
import { Landscape } from '../../../shared/landscape/landscape';
import { notBlank } from '../../../shared/validators';
import { UserApi } from '../../data/user-api';

const COMPLETE_ADDRESS = /^[^\s@]+@[^\s@]+\.[^\s@.]+$/;
const MAX_PASSWORD_BYTES = 72;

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
  selector: 'app-register-page',
  templateUrl: './register-page.html',
})
export class RegisterPage {
  private readonly userApi = inject(UserApi);
  private readonly session = inject(Session);
  private readonly router = inject(Router);

  protected readonly failure = signal('');
  protected readonly registerForm = form(
    signal({ email: '', username: '', password: '' }),
    (path) => {
      required(path.email, { message: 'Enter your email' });
      pattern(path.email, COMPLETE_ADDRESS, {
        message: 'Enter a complete address, such as jane@mail.com',
      });

      required(path.username, { message: 'Choose a username' });
      notBlank(path.username, 'The username cannot have only spaces');
      minLength(path.username, 5, { message: 'Use at least 5 characters' });
      maxLength(path.username, 24, { message: 'Use at most 24 characters' });

      required(path.password, { message: 'Choose a password' });
      notBlank(path.password, 'The password cannot have only spaces');
      minLength(path.password, 6, { message: 'Use at least 6 characters' });
      validate(path.password, ({ value }) =>
        new TextEncoder().encode(value()).length > MAX_PASSWORD_BYTES
          ? { kind: 'maxBytes', message: 'The password is too long' }
          : undefined,
      );
    },
    { submission: { action: () => this.register(), onInvalid: focusFirstError } },
  );

  private async register(): Promise<ValidationError.WithFieldTree[]> {
    this.failure.set('');
    const user = this.registerForm().value();
    try {
      await firstValueFrom(this.userApi.register(user));
    } catch (error) {
      return this.showErrors(error);
    }
    await this.logIn(user.email, user.password);
    return [];
  }

  /** The account exists at this point, so if the login fails the user goes on from its page, which says it. */
  private async logIn(email: string, password: string): Promise<void> {
    try {
      await firstValueFrom(this.session.logIn(email, password));
      await this.router.navigate(['/vehicles']);
    } catch {
      await this.router.navigate(['/login'], { queryParams: { registered: true } });
    }
  }

  private showErrors(error: unknown): ValidationError.WithFieldTree[] {
    const { email, username, password } = this.registerForm;
    const fields: Record<string, FieldTree<unknown>> = { email, username, password };
    const failure = toApiFailure(error, {
      USER_ALREADY_EXISTS: 'Someone already uses that email or that username.',
    });
    this.failure.set(toFormMessage(failure, fields));
    return toFieldErrors(failure, fields);
  }
}
