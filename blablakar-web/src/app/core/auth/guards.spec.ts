import { Component, signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { loggedInGuard, loggedOutGuard } from './guards';
import { Session } from './session';

@Component({ template: '' })
class Page {}

describe('guards', () => {
  async function urlAfterOpening(path: string, isLoggedIn: boolean): Promise<string> {
    TestBed.configureTestingModule({
      providers: [
        provideRouter([
          { path: 'vehicles', component: Page, canActivate: [loggedInGuard] },
          { path: 'login', component: Page, canActivate: [loggedOutGuard] },
        ]),
        { provide: Session, useValue: { isLoggedIn: signal(isLoggedIn) } },
      ],
    });
    await RouterTestingHarness.create(path);
    return TestBed.inject(Router).url;
  }

  it('sends a visitor to the login page, with the way back', async () => {
    expect(await urlAfterOpening('/vehicles', false)).toBe('/login?returnTo=%2Fvehicles');
  });

  it('lets a user who is logged in open the page', async () => {
    expect(await urlAfterOpening('/vehicles', true)).toBe('/vehicles');
  });

  it('sends a user who is logged in out of the login page', async () => {
    expect(await urlAfterOpening('/login', true)).toBe('/vehicles');
  });
});
