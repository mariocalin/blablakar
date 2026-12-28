import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { UsersService } from '../generated/api/api/users.service';
import { appConfig } from './app.config';

describe('appConfig', () => {
  it('calls the API with a relative path', () => {
    TestBed.configureTestingModule({
      providers: [...appConfig.providers, provideHttpClientTesting()],
    });
    const requests = TestBed.inject(HttpTestingController);

    TestBed.inject(UsersService).getCurrentUserInformation().subscribe();

    requests.expectOne('/api/v1/user');
    requests.verify();
  });
});
