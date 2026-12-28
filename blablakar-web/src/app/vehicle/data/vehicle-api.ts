import { HttpErrorResponse } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { catchError, forkJoin, map, Observable, of, tap, throwError } from 'rxjs';
import { VehiclesService } from '../../../generated/api/api/vehicles.service';
import { CreateVehicleRequest } from '../../../generated/api/model/create-vehicle-request';
import { VehicleResource } from '../../../generated/api/model/vehicle-resource';
import { KnownVehicles } from './known-vehicles';

export type Vehicle = VehicleResource;
export type NewVehicle = CreateVehicleRequest;

@Service()
export class VehicleApi {
  private readonly vehicles = inject(VehiclesService);
  private readonly knownVehicles = inject(KnownVehicles);

  create(vehicle: NewVehicle): Observable<Vehicle> {
    return this.vehicles
      .createVehicle(vehicle)
      .pipe(tap(({ id }) => this.knownVehicles.remember(id)));
  }

  /**
   * The vehicles of the user that this browser knows. The API cannot list them yet (`VEH-4.1`), so
   * this asks for each one, and leaves out the ones that belong to another user of the browser.
   */
  findMine(): Observable<Vehicle[]> {
    const ids = this.knownVehicles.ids();
    if (ids.length === 0) {
      return of([]);
    }
    return forkJoin(ids.map((id) => this.findIfMine(id))).pipe(
      map((vehicles) => vehicles.filter((vehicle) => vehicle !== null)),
    );
  }

  private findIfMine(id: string): Observable<Vehicle | null> {
    return this.vehicles
      .findVehicleById(id)
      .pipe(
        catchError((error: unknown) =>
          error instanceof HttpErrorResponse && error.status === 404
            ? of(null)
            : throwError(() => error),
        ),
      );
  }
}
