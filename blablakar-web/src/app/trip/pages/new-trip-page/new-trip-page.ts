import { Component, computed, inject, input, linkedSignal, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import {
  FieldTree,
  form,
  FormField,
  FormRoot,
  maxLength,
  required,
  validate,
  ValidationError,
} from '@angular/forms/signals';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatSelectModule } from '@angular/material/select';
import { RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { toApiFailure } from '../../../core/api/api-failure';
import { focusFirstError, toFieldErrors, toFormMessage } from '../../../shared/form-errors';
import { TripCard } from '../../../shared/trip-card/trip-card';
import { wholeNumberFromOne } from '../../../shared/validators';
import { Vehicle, VehicleApi } from '../../../vehicle/data/vehicle-api';
import { RouteMap } from '../../components/route-map/route-map';
import { CITIES, City } from '../../data/cities';
import { NewTrip, Trip, TripApi } from '../../data/trip-api';

/** `Date` cannot read a year of five digits as the input writes it, so the text is checked. */
const YEAR_AFTER_9999 = /^\d{5,}-/;

interface TripForm {
  vehicleId: string;
  origin: City | null;
  destination: City | null;
  /** The local time of the user, as the input writes it: 2030-01-01T10:00. */
  date: string;
  seats: number | null;
  name: string;
}

const EMPTY_TRIP: TripForm = {
  vehicleId: '',
  origin: null,
  destination: null,
  date: '',
  seats: null,
  name: '',
};

@Component({
  imports: [
    FormField,
    FormRoot,
    MatButtonModule,
    MatIconModule,
    MatInputModule,
    MatProgressBarModule,
    MatSelectModule,
    RouteMap,
    RouterLink,
    TripCard,
  ],
  selector: 'app-new-trip-page',
  styleUrl: './new-trip-page.css',
  templateUrl: './new-trip-page.html',
})
export class NewTripPage {
  private readonly tripApi = inject(TripApi);
  private readonly vehicleApi = inject(VehicleApi);

  /** The id of the vehicle that the user comes from, in the query string. */
  readonly vehicle = input<string>();

  protected readonly cities = CITIES;
  protected readonly vehicles = rxResource({ stream: () => this.vehicleApi.findMine() });
  /** It starts again with the form, when the user opens the page for another vehicle. */
  protected readonly published = linkedSignal<string | undefined, Trip | null>({
    source: this.vehicle,
    computation: () => null,
  });
  protected readonly failure = signal('');

  private readonly trip = linkedSignal<TripForm>(() => ({
    ...EMPTY_TRIP,
    vehicleId: this.initialVehicleId(),
  }));

  protected readonly tripForm = form(
    this.trip,
    (path) => {
      required(path.vehicleId, { message: 'Choose a vehicle' });
      required(path.origin, { message: 'Choose where you start' });
      required(path.destination, { message: 'Choose where you go' });
      validate(path.destination, ({ value, valueOf }) =>
        value() !== null && value()?.name === valueOf(path.origin)?.name
          ? { kind: 'sameCity', message: 'Choose a different city from the origin' }
          : undefined,
      );

      required(path.date, { message: 'Choose the date and the time' });
      validate(path.date, ({ value }) => validateTripDate(value()));

      wholeNumberFromOne(path.seats, 'Enter a whole number, from 1');
      validate(path.seats, ({ value }) => {
        const seats = value();
        const max = this.selectedVehicle()?.seats;
        return seats !== null && max !== undefined && seats > max
          ? { kind: 'seatsOfVehicle', message: `This vehicle only has ${max}` }
          : undefined;
      });

      maxLength(path.name, 200, { message: 'Use at most 200 characters' });
    },
    { submission: { action: () => this.publish(), onInvalid: focusFirstError } },
  );

  protected readonly selectedVehicle = computed(() =>
    this.myVehicles().find(({ id }) => id === this.trip().vehicleId),
  );
  protected readonly preview = computed(() => {
    const { origin, destination, date, seats } = this.trip();
    return {
      name: this.tripName(),
      origin: origin?.name ?? '',
      destination: destination?.name ?? '',
      date,
      seats: seats ?? this.selectedVehicle()?.seats ?? null,
    };
  });

  protected publishAnother(): void {
    this.tripForm().reset({ ...EMPTY_TRIP, vehicleId: this.trip().vehicleId });
    this.published.set(null);
  }

  private async publish(): Promise<ValidationError.WithFieldTree[]> {
    this.failure.set('');
    try {
      this.published.set(await firstValueFrom(this.tripApi.create(this.toNewTrip())));
      return [];
    } catch (error) {
      return this.showErrors(error);
    }
  }

  private toNewTrip(): NewTrip {
    const { vehicleId, origin, destination, date, seats } = this.trip();
    return {
      vehicleId,
      name: this.tripName(),
      date: new Date(date).toISOString(),
      origin: toLocation(origin),
      destination: toLocation(destination),
      // The API offers all the seats of the vehicle when it is missing
      seats: seats ?? undefined,
    };
  }

  /** The API needs a name, so a trip without one gets the name of its route. */
  private tripName(): string {
    const { name, origin, destination } = this.trip();
    if (name.trim() !== '') {
      return name.trim();
    }
    return origin && destination ? `${origin.name} - ${destination.name}` : '';
  }

  private showErrors(error: unknown): ValidationError.WithFieldTree[] {
    const { vehicleId, origin, destination, date, seats, name } = this.tripForm;
    const fields: Record<string, FieldTree<unknown>> = {
      vehicleId,
      origin,
      destination,
      date,
      seats,
      name,
    };
    const failure = toApiFailure(error, {
      DATE_IS_PAST: 'The date of the trip has passed. Choose a later one.',
      SEATS_EXCEED_VEHICLE: 'The vehicle does not have that many seats.',
      VEHICLE_NOT_OWNER: 'That vehicle is not yours. Choose another one.',
    });
    this.failure.set(toFormMessage(failure, fields));
    return toFieldErrors(failure, fields);
  }

  private initialVehicleId(): string {
    const vehicles = this.myVehicles();
    const asked = vehicles.find(({ id }) => id === this.vehicle());
    return (asked ?? vehicles.at(0))?.id ?? '';
  }

  private myVehicles(): Vehicle[] {
    return this.vehicles.hasValue() ? this.vehicles.value() : [];
  }
}

function validateTripDate(value: string): ValidationError | undefined {
  if (value === '') {
    return undefined;
  }
  const date = new Date(value);
  if (date <= new Date()) {
    return { kind: 'past', message: 'Choose a date in the future' };
  }
  if (YEAR_AFTER_9999.test(value) || date.getUTCFullYear() > 9999) {
    return { kind: 'year', message: 'The year must be at most 9999' };
  }
  return undefined;
}

function toLocation(city: City | null): NewTrip['origin'] {
  if (!city) {
    throw new Error('The form is not valid without a city');
  }
  return { latitude: city.latitude, longitude: city.longitude };
}
