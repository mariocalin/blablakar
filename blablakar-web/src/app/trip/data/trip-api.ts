import { inject, Service } from '@angular/core';
import { Observable } from 'rxjs';
import { TripsService } from '../../../generated/api/api/trips.service';
import { CreateTripRequest } from '../../../generated/api/model/create-trip-request';
import { TripResource } from '../../../generated/api/model/trip-resource';

export type Trip = TripResource;
export type NewTrip = CreateTripRequest;

@Service()
export class TripApi {
  private readonly trips = inject(TripsService);

  create(trip: NewTrip): Observable<Trip> {
    return this.trips.createTrip(trip);
  }
}
