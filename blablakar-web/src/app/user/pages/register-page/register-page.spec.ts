import { HttpErrorResponse } from '@angular/common/http';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { of, throwError } from 'rxjs';
import { alertOf, errorOf, submit, write } from '../../../../testing/form';
import { Session } from '../../../core/auth/session';
import { provideIcons } from '../../../shared/icons';
import { UserApi } from '../../data/user-api';
import { RegisterPage } from './register-page';

describe('RegisterPage', () => {
  const register = vi.fn();
  const logIn = vi.fn();
  let fixture: ComponentFixture<RegisterPage>;
  let navigate: ReturnType<typeof vi.spyOn>;

  beforeEach(async () => {
    register.mockReset().mockReturnValue(of(undefined));
    logIn.mockReset().mockReturnValue(of(undefined));
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        provideIcons(),
        { provide: UserApi, useValue: { register } },
        { provide: Session, useValue: { logIn } },
      ],
    });
    navigate = vi.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);
    fixture = TestBed.createComponent(RegisterPage);
    await fixture.whenStable();
    write(fixture, 'Email', 'jane@mail.com');
    write(fixture, 'Username', 'janedoe');
    write(fixture, 'Password', '12345ABCDE');
  });

  it('registers the user and logs in', async () => {
    await submit(fixture);

    expect(register).toHaveBeenCalledWith({
      email: 'jane@mail.com',
      username: 'janedoe',
      password: '12345ABCDE',
    });
    expect(logIn).toHaveBeenCalledWith('jane@mail.com', '12345ABCDE');
    expect(navigate).toHaveBeenCalledWith(['/vehicles']);
  });

  it('opens the login page, which says that the account exists, when only the login fails', async () => {
    logIn.mockReturnValue(throwError(() => new HttpErrorResponse({ status: 0 })));

    await submit(fixture);

    expect(navigate).toHaveBeenCalledWith(['/login'], { queryParams: { registered: true } });
  });

  it.each([
    ['Email', 'jane@localhost', 'Enter a complete address, such as jane@mail.com'],
    ['Username', 'jane', 'Use at least 5 characters'],
    ['Username', 'j'.repeat(25), 'Use at most 24 characters'],
    ['Username', '      ', 'The username cannot have only spaces'],
    ['Password', '12345', 'Use at least 6 characters'],
    ['Password', '€'.repeat(25), 'The password is too long'],
  ])('rejects the %s "%s"', async (label, value, message) => {
    write(fixture, label, value);

    await submit(fixture);

    expect(errorOf(fixture, label)).toBe(message);
    expect(register).not.toHaveBeenCalled();
  });

  it('says that the user already exists', async () => {
    const error = { type: 'USER_ALREADY_EXISTS', reason: 'User already exists', error: {} };
    register.mockReturnValue(throwError(() => new HttpErrorResponse({ status: 400, error })));

    await submit(fixture);

    expect(alertOf(fixture)).toBe('Someone already uses that email or that username.');
    expect(logIn).not.toHaveBeenCalled();
  });

  it('shows the errors of the API next to their fields', async () => {
    const error = { type: 'WRONG_PARAMETERS', reason: '', error: { email: 'not valid' } };
    register.mockReturnValue(throwError(() => new HttpErrorResponse({ status: 400, error })));

    await submit(fixture);

    expect(errorOf(fixture, 'Email')).toBe('not valid');
  });
});
