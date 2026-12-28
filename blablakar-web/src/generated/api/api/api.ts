export * from './authentication.service';
import { AuthenticationService } from './authentication.service';
export * from './trips.service';
import { TripsService } from './trips.service';
export * from './users.service';
import { UsersService } from './users.service';
export * from './vehicles.service';
import { VehiclesService } from './vehicles.service';
export const APIS = [AuthenticationService, TripsService, UsersService, VehiclesService];
