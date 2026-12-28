import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideApi } from '../../../generated/api/provide-api';
import { TripApi } from './trip-api';

describe('TripApi', () => {
  it('creates a trip', () => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), provideApi('')],
    });
    const trip = {
      vehicleId: 'a-vehicle',
      name: 'Murcia - Madrid',
      date: '2030-01-01T09:00:00.000Z',
      origin: { latitude: 38, longitude: -1.1 },
      destination: { latitude: 40.4, longitude: -3.7 },
    };

    TestBed.inject(TripApi).create(trip).subscribe();

    const { request } = TestBed.inject(HttpTestingController).expectOne('/api/v1/trip/');
    expect(request.method).toBe('POST');
    expect(request.body).toEqual(trip);
  });
});
