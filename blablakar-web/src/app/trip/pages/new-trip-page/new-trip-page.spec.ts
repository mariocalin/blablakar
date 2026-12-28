import { HarnessLoader } from '@angular/cdk/testing';
import { TestbedHarnessEnvironment } from '@angular/cdk/testing/testbed';
import { HttpErrorResponse } from '@angular/common/http';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { MatButtonHarness } from '@angular/material/button/testing';
import { MatFormFieldHarness } from '@angular/material/form-field/testing';
import { MatSelectHarness } from '@angular/material/select/testing';
import { provideRouter } from '@angular/router';
import { of, throwError } from 'rxjs';
import { alertOf, errorOf, submit, write } from '../../../../testing/form';
import { provideIcons } from '../../../shared/icons';
import { VehicleApi } from '../../../vehicle/data/vehicle-api';
import { NewTrip, TripApi } from '../../data/trip-api';
import { NewTripPage } from './new-trip-page';

describe('NewTripPage', () => {
  const DATE = '2090-01-01T10:00';
  const VEHICLES = [
    { id: 'one', model: 'Dacia Sandero', licensePlate: 'ES1234BCD', seats: 4 },
    { id: 'two', model: 'Seat Ibiza', licensePlate: 'ES5678FGH', seats: 2 },
  ];
  const create = vi.fn();
  const findMine = vi.fn();
  let fixture: ComponentFixture<NewTripPage>;
  let loader: HarnessLoader;

  beforeEach(() => {
    findMine.mockReset().mockReturnValue(of(VEHICLES));
    create.mockReset().mockImplementation((trip: NewTrip) => of({ ...trip, seats: 2 }));
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        provideIcons(),
        { provide: TripApi, useValue: { create } },
        { provide: VehicleApi, useValue: { findMine } },
      ],
    });
    fixture = TestBed.createComponent(NewTripPage);
    loader = TestbedHarnessEnvironment.loader(fixture);
  });

  async function choose(label: string, option: string): Promise<void> {
    const field = await loader.getHarness(
      MatFormFieldHarness.with({ floatingLabelText: new RegExp(`^${label}`) }),
    );
    const select = await field.getControl(MatSelectHarness);
    await select?.clickOptions({ text: option });
  }

  async function fillIn(vehicle = 'two'): Promise<void> {
    fixture.componentRef.setInput('vehicle', vehicle);
    await fixture.whenStable();
    await choose('From', 'Murcia');
    await choose('To', 'Madrid');
    write(fixture, 'Date', DATE);
  }

  async function publishAnother(): Promise<void> {
    const button = await loader.getHarness(MatButtonHarness.with({ text: 'Publish another trip' }));
    await button.click();
  }

  function rejectWith(type: string, error: Record<string, string> = {}): void {
    const body = { type, reason: 'The reason', error };
    create.mockReturnValue(throwError(() => new HttpErrorResponse({ status: 400, error: body })));
  }

  function text(): string {
    return (fixture.nativeElement as HTMLElement).textContent ?? '';
  }

  it('publishes the trip in UTC, with the vehicle of the address and the name of the route', async () => {
    await fillIn();

    await submit(fixture);

    expect(create).toHaveBeenCalledWith({
      vehicleId: 'two',
      name: 'Murcia - Madrid',
      date: new Date(DATE).toISOString(),
      origin: { latitude: 37.9922, longitude: -1.1307 },
      destination: { latitude: 40.4168, longitude: -3.7038 },
      seats: undefined,
    });
    expect(text()).toContain('Your trip is published');
  });

  it('sends the name and the seats that the user writes', async () => {
    await fillIn();
    write(fixture, 'Name', 'Weekend');
    write(fixture, 'Seats', '1');

    await submit(fixture);

    expect(create).toHaveBeenCalledWith(expect.objectContaining({ name: 'Weekend', seats: 1 }));
  });

  it('chooses the first vehicle when the address has none', async () => {
    await fillIn('');

    await submit(fixture);

    expect(create).toHaveBeenCalledWith(expect.objectContaining({ vehicleId: 'one' }));
  });

  it('publishes another trip with the same vehicle and an empty form', async () => {
    await fillIn();
    await submit(fixture);

    await publishAnother();
    await submit(fixture);

    expect(errorOf(fixture, 'From')).toBe('Choose where you start');
    expect(errorOf(fixture, 'Vehicle')).toBeUndefined();
    expect(create).toHaveBeenCalledOnce();
  });

  it('rejects a destination that is the origin', async () => {
    await fillIn();
    await choose('To', 'Murcia');

    await submit(fixture);

    expect(errorOf(fixture, 'To')).toBe('Choose a different city from the origin');
    expect(create).not.toHaveBeenCalled();
  });

  it.each([
    ['Date', '2020-01-01T10:00', 'Choose a date in the future'],
    ['Date', '12026-01-01T10:00', 'The year must be at most 9999'],
    ['Seats', '3', 'This vehicle only has 2'],
    ['Seats', '0', 'Enter a whole number, from 1'],
    ['Name', 'n'.repeat(201), 'Use at most 200 characters'],
  ])('rejects the %s "%s"', async (label, value, message) => {
    await fillIn();
    write(fixture, label, value);

    await submit(fixture);

    expect(errorOf(fixture, label)).toBe(message);
    expect(create).not.toHaveBeenCalled();
  });

  it('shows an empty form when the user opens the page again without a vehicle', async () => {
    await fillIn();
    await submit(fixture);
    expect(text()).toContain('Your trip is published');

    fixture.componentRef.setInput('vehicle', undefined);
    await fixture.whenStable();

    expect(text()).not.toContain('Your trip is published');
    expect(fixture.nativeElement.querySelector('form')).not.toBeNull();
  });

  it.each([
    ['DATE_IS_PAST', 'The date of the trip has passed. Choose a later one.'],
    ['SEATS_EXCEED_VEHICLE', 'The vehicle does not have that many seats.'],
    ['VEHICLE_NOT_OWNER', 'That vehicle is not yours. Choose another one.'],
  ])('explains the error %s of the API', async (type, message) => {
    rejectWith(type);
    await fillIn();

    await submit(fixture);

    expect(alertOf(fixture)).toBe(message);
  });

  it('shows the errors of the API next to their fields, and the others in the form', async () => {
    rejectWith('WRONG_PARAMETERS', { date: 'not valid', 'origin.latitude': 'too big' });
    await fillIn();

    await submit(fixture);

    expect(errorOf(fixture, 'Date')).toBe('not valid');
    expect(alertOf(fixture)).toBe('origin.latitude: too big');
  });

  it('lets the user try again when there is no connection', async () => {
    create.mockReturnValue(throwError(() => new HttpErrorResponse({ status: 0 })));
    await fillIn();

    await submit(fixture);
    expect(alertOf(fixture)).toContain('Check your connection');
    await submit(fixture);

    expect(create).toHaveBeenCalledTimes(2);
  });

  it('asks for a vehicle first', async () => {
    findMine.mockReturnValue(of([]));

    await fixture.whenStable();

    expect(text()).toContain('Add your car first');
  });
});
