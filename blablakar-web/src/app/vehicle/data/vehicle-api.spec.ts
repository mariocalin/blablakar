import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { firstValueFrom } from 'rxjs';
import { provideApi } from '../../../generated/api/provide-api';
import { Vehicle, VehicleApi } from './vehicle-api';

describe('VehicleApi', () => {
  const NEW_VEHICLE = { model: 'Dacia Sandero', seats: 4, licensePlate: 'ES1234BCD' };
  let requests: HttpTestingController;
  let api: VehicleApi;

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), provideApi('')],
    });
    requests = TestBed.inject(HttpTestingController);
    api = TestBed.inject(VehicleApi);
  });

  afterEach(() => requests.verify());

  function create(id: string): Vehicle {
    const vehicle = { ...NEW_VEHICLE, id, ownerId: 'jane', registrationDate: '2020-05-01' };
    api.create(NEW_VEHICLE).subscribe();
    requests.expectOne('/api/v1/vehicle/').flush(vehicle);
    return vehicle;
  }

  it('finds the vehicles that it created', async () => {
    const vehicle = create('one');

    const found = firstValueFrom(api.findMine());
    requests.expectOne('/api/v1/vehicle/one').flush(vehicle);

    expect(await found).toEqual([vehicle]);
  });

  it('leaves out the vehicles that belong to another user of the browser', async () => {
    create('one');
    const mine = create('two');

    const found = firstValueFrom(api.findMine());
    requests.expectOne('/api/v1/vehicle/one').flush(null, { status: 404, statusText: 'Not Found' });
    requests.expectOne('/api/v1/vehicle/two').flush(mine);

    expect(await found).toEqual([mine]);
  });

  it('fails when the API fails', async () => {
    create('one');

    const found = firstValueFrom(api.findMine());
    requests.expectOne('/api/v1/vehicle/one').flush(null, { status: 500, statusText: 'Error' });

    await expect(found).rejects.toMatchObject({ status: 500 });
  });

  it('does not call the API when it knows no vehicles', async () => {
    expect(await firstValueFrom(api.findMine())).toEqual([]);
  });
});
