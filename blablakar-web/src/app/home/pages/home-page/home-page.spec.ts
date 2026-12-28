import { signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { Session } from '../../../core/auth/session';
import { provideIcons } from '../../../shared/icons';
import { HomePage } from './home-page';

describe('HomePage', () => {
  async function linksFor(isLoggedIn: boolean): Promise<(string | null)[]> {
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        provideIcons(),
        { provide: Session, useValue: { isLoggedIn: signal(isLoggedIn) } },
      ],
    });
    const fixture = TestBed.createComponent(HomePage);
    await fixture.whenStable();
    const page = fixture.nativeElement as HTMLElement;
    return [...page.querySelectorAll('.actions a')].map((link) => link.getAttribute('href'));
  }

  it('invites a visitor to create an account or log in', async () => {
    expect(await linksFor(false)).toEqual(['/register', '/login']);
  });

  it('takes a user who is logged in to their trips and vehicles', async () => {
    expect(await linksFor(true)).toEqual(['/trips/new', '/vehicles']);
  });
});
