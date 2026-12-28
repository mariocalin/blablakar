import { inject, Service } from '@angular/core';
import { map, Observable } from 'rxjs';
import { UsersService } from '../../../generated/api/api/users.service';
import { RegisterUserRequest } from '../../../generated/api/model/register-user-request';

export type NewUser = RegisterUserRequest;

@Service()
export class UserApi {
  private readonly users = inject(UsersService);

  register(user: NewUser): Observable<void> {
    return this.users.registerUser(user).pipe(map(() => undefined));
  }
}
