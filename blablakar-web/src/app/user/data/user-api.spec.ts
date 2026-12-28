import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideApi } from '../../../generated/api/provide-api';
import { UserApi } from './user-api';

describe('UserApi', () => {
  it('registers a user', () => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), provideApi('')],
    });
    const user = { email: 'jane@mail.com', username: 'janedoe', password: '12345ABCDE' };

    TestBed.inject(UserApi).register(user).subscribe();

    const { request } = TestBed.inject(HttpTestingController).expectOne('/api/v1/user/register');
    expect(request.method).toBe('POST');
    expect(request.body).toEqual(user);
  });
});
