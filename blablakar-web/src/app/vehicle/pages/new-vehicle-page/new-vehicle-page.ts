import { Component, inject, signal } from '@angular/core';
import {
  FieldTree,
  form,
  FormField,
  FormRoot,
  maxLength,
  pattern,
  required,
  validate,
  ValidationError,
} from '@angular/forms/signals';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatSnackBar } from '@angular/material/snack-bar';
import { Router } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { toApiFailure } from '../../../core/api/api-failure';
import { focusFirstError, toFieldErrors, toFormMessage } from '../../../shared/form-errors';
import { notBlank, wholeNumberFromOne } from '../../../shared/validators';
import { VehicleCard } from '../../components/vehicle-card/vehicle-card';
import { NewVehicle, VehicleApi } from '../../data/vehicle-api';

/** The user can write it in lower case: the page sends it in upper case. */
const LICENSE_PLATE = /^[A-Z]{2}[0-9]{4}[B-DF-HJ-NP-TV-Z]{3}$/i;
/** From 1900 to 9999, in the format of an input of type date. */
const REGISTRATION_DATE = /^(19|[2-9]\d)\d{2}-/;

interface VehicleForm {
  model: string;
  licensePlate: string;
  seats: number | null;
  registrationDate: string;
}

@Component({
  imports: [FormField, FormRoot, MatButtonModule, MatIconModule, MatInputModule, VehicleCard],
  selector: 'app-new-vehicle-page',
  styleUrl: './new-vehicle-page.css',
  templateUrl: './new-vehicle-page.html',
})
export class NewVehiclePage {
  private readonly vehicleApi = inject(VehicleApi);
  private readonly router = inject(Router);
  private readonly snackBar = inject(MatSnackBar);

  protected readonly failure = signal('');
  protected readonly vehicleForm = form(
    signal<VehicleForm>({ model: '', licensePlate: '', seats: 4, registrationDate: '' }),
    (path) => {
      required(path.model, { message: 'Enter the model' });
      notBlank(path.model, 'The model cannot have only spaces');
      maxLength(path.model, 100, { message: 'Use at most 100 characters' });

      required(path.licensePlate, { message: 'Enter the license plate' });
      pattern(path.licensePlate, LICENSE_PLATE, {
        message: 'Use two letters, four numbers and three consonants, such as ES1234BCD',
      });

      required(path.seats, { message: 'Enter the number of seats' });
      wholeNumberFromOne(path.seats, 'Enter a whole number, from 1');

      validate(path.registrationDate, ({ value }) => validateRegistrationDate(value()));
    },
    { submission: { action: () => this.create(), onInvalid: focusFirstError } },
  );

  private async create(): Promise<ValidationError.WithFieldTree[]> {
    this.failure.set('');
    try {
      const vehicle = await firstValueFrom(this.vehicleApi.create(this.toNewVehicle()));
      this.snackBar.open(`${vehicle.model} added`, undefined, { duration: 4000 });
      await this.router.navigate(['/vehicles']);
      return [];
    } catch (error) {
      return this.showErrors(error);
    }
  }

  private toNewVehicle(): NewVehicle {
    const { model, licensePlate, seats, registrationDate } = this.vehicleForm().value();
    return {
      model: model.trim(),
      licensePlate: licensePlate.toUpperCase(),
      seats: Number(seats),
      // The API uses the current date when it is missing
      registrationDate: registrationDate || undefined,
    };
  }

  private showErrors(error: unknown): ValidationError.WithFieldTree[] {
    const { model, licensePlate, seats, registrationDate } = this.vehicleForm;
    const fields: Record<string, FieldTree<unknown>> = {
      model,
      licensePlate,
      seats,
      registrationDate,
    };
    const failure = toApiFailure(error, {
      LICENSE_PLATE_ALREADY_EXISTS: 'Another vehicle already has that license plate.',
      REGISTRATION_DATE_IS_FUTURE: 'The registration date cannot be after today.',
    });
    this.failure.set(toFormMessage(failure, fields));
    return toFieldErrors(failure, fields);
  }
}

function validateRegistrationDate(value: string): ValidationError | undefined {
  if (value === '') {
    return undefined;
  }
  if (!REGISTRATION_DATE.test(value)) {
    return { kind: 'year', message: 'The year must be from 1900 to 9999' };
  }
  // The API compares it with the current date in UTC
  const today = new Date().toISOString().slice(0, 10);
  return value > today ? { kind: 'future', message: 'Choose today or an earlier date' } : undefined;
}
