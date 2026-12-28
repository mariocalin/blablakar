import { signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { of } from 'rxjs';
import { routes } from './app.routes';
import { Session } from './core/auth/session';
import { provideIcons } from './shared/icons';
import { VehicleApi } from './vehicle/data/vehicle-api';
// The routes load these files when they open. Loaded here, their time does not count in the first test
import './home/pages/not-found-page/not-found-page';
import './user/user.routes';
import './vehicle/vehicle.routes';

describe('routes', () => {
  async function open(path: string, isLoggedIn: boolean): Promise<string | null | undefined> {
    TestBed.configureTestingModule({
      providers: [
        provideRouter(routes),
        provideIcons(),
        { provide: Session, useValue: { isLoggedIn: signal(isLoggedIn) } },
        { provide: VehicleApi, useValue: { findMine: () => of([]) } },
      ],
    });
    const harness = await RouterTestingHarness.create(path);
    return harness.routeNativeElement?.querySelector('h1')?.textContent;
  }

  it.each(['/vehicles', '/vehicles/new', '/trips/new'])(
    'asks a visitor to log in to open %s',
    async (path) => {
      expect(await open(path, false)).toBe('Log in');
      expect(TestBed.inject(Router).parseUrl(TestBed.inject(Router).url).queryParams).toEqual({
        returnTo: path,
      });
    },
  );

  it.each(['/login', '/register'])(
    'opens the vehicles instead of %s after the login',
    async (path) => {
      expect(await open(path, true)).toBe('My vehicles');
    },
  );

  it('says that a page does not exist', async () => {
    expect(await open('/nowhere', false)).toBe('This road goes nowhere');
  });
});
