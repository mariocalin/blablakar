import { HttpErrorResponse } from '@angular/common/http';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { of, throwError } from 'rxjs';
import { alertOf, errorOf, submit, write } from '../../../../testing/form';
import { Session } from '../../../core/auth/session';
import { provideIcons } from '../../../shared/icons';
import { LoginPage } from './login-page';

describe('LoginPage', () => {
  const logIn = vi.fn();
  let fixture: ComponentFixture<LoginPage>;
  let navigateByUrl: ReturnType<typeof vi.spyOn>;

  beforeEach(async () => {
    logIn.mockReset();
    TestBed.configureTestingModule({
      providers: [provideRouter([]), provideIcons(), { provide: Session, useValue: { logIn } }],
    });
    navigateByUrl = vi.spyOn(TestBed.inject(Router), 'navigateByUrl').mockResolvedValue(true);
    fixture = TestBed.createComponent(LoginPage);
    await fixture.whenStable();
  });

  async function logInAsJane(): Promise<void> {
    write(fixture, 'Email', 'jane@mail.com');
    write(fixture, 'Password', '12345ABCDE');
    await submit(fixture);
  }

  function text(): string {
    return (fixture.nativeElement as HTMLElement).textContent ?? '';
  }

  it('goes back to the page that the user asked for', async () => {
    logIn.mockReturnValue(of(undefined));
    fixture.componentRef.setInput('returnTo', '/trips/new');

    await logInAsJane();

    expect(logIn).toHaveBeenCalledWith('jane@mail.com', '12345ABCDE');
    expect(navigateByUrl).toHaveBeenCalledWith('/trips/new');
  });

  it('opens the vehicles when the user did not ask for a page', async () => {
    logIn.mockReturnValue(of(undefined));

    await logInAsJane();

    expect(navigateByUrl).toHaveBeenCalledWith('/vehicles');
  });

  it('says that the credentials are wrong, and lets the user try again', async () => {
    logIn.mockReturnValue(throwError(() => new HttpErrorResponse({ status: 401 })));

    await logInAsJane();
    expect(alertOf(fixture)).toBe('The email or the password is wrong.');
    await submit(fixture);

    expect(logIn).toHaveBeenCalledTimes(2);
  });

  it('invites a visitor to create an account', () => {
    expect(text()).toContain('Create an account');
    expect(text()).not.toContain('Your account is ready');
  });

  it('tells a user who has just registered that the account is ready', async () => {
    fixture.componentRef.setInput('registered', 'true');
    await fixture.whenStable();

    expect(text()).toContain('Your account is ready');
    expect(text()).not.toContain('Create an account');
  });

  it('asks for the email and the password', async () => {
    await submit(fixture);

    expect(errorOf(fixture, 'Email')).toBe('Enter your email');
    expect(errorOf(fixture, 'Password')).toBe('Enter your password');
    expect(logIn).not.toHaveBeenCalled();
  });

  it('moves the focus to the first wrong field', async () => {
    write(fixture, 'Email', 'jane@mail.com');

    await submit(fixture);

    expect(document.activeElement?.getAttribute('type')).toBe('password');
  });
});
