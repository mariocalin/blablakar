import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { Observable, of, throwError } from 'rxjs';
import { provideIcons } from '../../../shared/icons';
import { Vehicle, VehicleApi } from '../../data/vehicle-api';
import { VehicleListPage } from './vehicle-list-page';

describe('VehicleListPage', () => {
  const DACIA = { id: 'one', model: 'Dacia Sandero', licensePlate: 'ES1234BCD', seats: 4 };
  const findMine = vi.fn();
  let fixture: ComponentFixture<VehicleListPage>;

  async function open(vehicles: Observable<Partial<Vehicle>[]>): Promise<HTMLElement> {
    findMine.mockReset().mockReturnValue(vehicles);
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        provideIcons(),
        { provide: VehicleApi, useValue: { findMine } },
      ],
    });
    fixture = TestBed.createComponent(VehicleListPage);
    await fixture.whenStable();
    return fixture.nativeElement as HTMLElement;
  }

  it('shows each vehicle, with the way to publish a trip', async () => {
    const page = await open(of([DACIA]));

    const card = page.querySelector('mat-card');
    expect(card?.textContent).toContain('Dacia Sandero');
    expect(card?.textContent).toContain('ES1234BCD');
    expect(card?.querySelector('a')?.getAttribute('href')).toBe('/trips/new?vehicle=one');
  });

  it('invites a user without vehicles to add one', async () => {
    const page = await open(of([]));

    expect(page.querySelector('.notice a')?.getAttribute('href')).toBe('/vehicles/new');
  });

  it('lets the user try again when the vehicles do not load', async () => {
    const page = await open(throwError(() => new Error('No connection')));

    findMine.mockReturnValue(of([DACIA]));
    page.querySelector<HTMLButtonElement>('[role="alert"] button')?.click();
    await fixture.whenStable();

    expect(page.querySelector('[role="alert"]')).toBeNull();
    expect(page.querySelector('mat-card')?.textContent).toContain('Dacia Sandero');
  });
});
