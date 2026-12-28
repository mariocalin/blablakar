import { HttpErrorResponse } from '@angular/common/http';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { MatSnackBar } from '@angular/material/snack-bar';
import { provideRouter, Router } from '@angular/router';
import { of, throwError } from 'rxjs';
import { alertOf, errorOf, submit, write } from '../../../../testing/form';
import { provideIcons } from '../../../shared/icons';
import { VehicleApi } from '../../data/vehicle-api';
import { NewVehiclePage } from './new-vehicle-page';

describe('NewVehiclePage', () => {
  const create = vi.fn();
  const openSnackBar = vi.fn();
  let fixture: ComponentFixture<NewVehiclePage>;
  let navigate: ReturnType<typeof vi.spyOn>;

  beforeEach(async () => {
    openSnackBar.mockReset();
    create.mockReset().mockReturnValue(of({ model: 'Dacia Sandero' }));
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        provideIcons(),
        { provide: VehicleApi, useValue: { create } },
        { provide: MatSnackBar, useValue: { open: openSnackBar } },
      ],
    });
    navigate = vi.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);
    fixture = TestBed.createComponent(NewVehiclePage);
    await fixture.whenStable();
    write(fixture, 'Model', 'Dacia Sandero');
    write(fixture, 'License plate', 'es1234bcd');
  });

  it('creates the vehicle, with the license plate in upper case', async () => {
    write(fixture, 'Registration date', '2020-05-01');

    await submit(fixture);

    expect(create).toHaveBeenCalledWith({
      model: 'Dacia Sandero',
      licensePlate: 'ES1234BCD',
      seats: 4,
      registrationDate: '2020-05-01',
    });
    expect(navigate).toHaveBeenCalledWith(['/vehicles']);
    expect(openSnackBar.mock.calls[0]?.[0]).toBe('Dacia Sandero added');
  });

  it('sends the model without the spaces around it', async () => {
    write(fixture, 'Model', ' Seat Ibiza ');

    await submit(fixture);

    expect(create).toHaveBeenCalledWith(expect.objectContaining({ model: 'Seat Ibiza' }));
  });

  it('does not send the registration date when it is empty', async () => {
    await submit(fixture);

    expect(create).toHaveBeenCalledWith(expect.objectContaining({ registrationDate: undefined }));
  });

  it.each([
    ['Model', ' ', 'The model cannot have only spaces'],
    ['Model', 'm'.repeat(101), 'Use at most 100 characters'],
    ['License plate', 'ES1234ABC', 'Use two letters, four numbers and three consonants'],
    ['Seats', '0', 'Enter a whole number, from 1'],
    ['Seats', '2.5', 'Enter a whole number, from 1'],
    ['Registration date', '1899-12-31', 'The year must be from 1900 to 9999'],
    ['Registration date', '9999-12-31', 'Choose today or an earlier date'],
  ])('rejects the %s "%s"', async (label, value, message) => {
    write(fixture, label, value);

    await submit(fixture);

    expect(errorOf(fixture, label)).toContain(message);
    expect(create).not.toHaveBeenCalled();
  });

  it('shows the errors of the API next to their fields', async () => {
    const error = { type: 'WRONG_PARAMETERS', reason: '', error: { model: 'not valid' } };
    create.mockReturnValue(throwError(() => new HttpErrorResponse({ status: 400, error })));

    await submit(fixture);

    expect(errorOf(fixture, 'Model')).toBe('not valid');
  });

  it.each([
    ['LICENSE_PLATE_ALREADY_EXISTS', 'Another vehicle already has that license plate.'],
    ['REGISTRATION_DATE_IS_FUTURE', 'The registration date cannot be after today.'],
  ])('explains the error %s of the API', async (type, message) => {
    const error = { type, reason: '', error: {} };
    create.mockReturnValue(throwError(() => new HttpErrorResponse({ status: 400, error })));

    await submit(fixture);

    expect(alertOf(fixture)).toBe(message);
    expect(navigate).not.toHaveBeenCalled();
  });
});
