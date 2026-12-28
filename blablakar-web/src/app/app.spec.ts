import { signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { App } from './app';
import { Session } from './core/auth/session';
import { provideIcons } from './shared/icons';

describe('App', () => {
  const isLoggedIn = signal(false);
  const logOut = vi.fn();

  async function open(): Promise<HTMLElement> {
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        provideIcons(),
        { provide: Session, useValue: { isLoggedIn, logOut } },
      ],
    });
    const fixture = TestBed.createComponent(App);
    await fixture.whenStable();
    return fixture.nativeElement as HTMLElement;
  }

  it('shows the name of the product and the way in to a visitor', async () => {
    isLoggedIn.set(false);

    const page = await open();

    expect(page.querySelector('app-logo')?.textContent).toContain('Blablakar');
    expect(page.querySelector('nav')?.textContent).toContain('Create account');
    expect(page.querySelector('nav')?.textContent).not.toContain('My vehicles');
  });

  it('lets a user who is logged in log out', async () => {
    isLoggedIn.set(true);
    const page = await open();
    expect(page.querySelector('nav')?.textContent).toContain('My vehicles');
    const navigate = vi.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);

    page.querySelector<HTMLButtonElement>('button[aria-label="Log out"]')?.click();

    expect(logOut).toHaveBeenCalledOnce();
    expect(navigate).toHaveBeenCalledWith(['/']);
  });
});
