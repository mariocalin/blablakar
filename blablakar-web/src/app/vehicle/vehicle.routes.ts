import { Routes } from '@angular/router';
import { provideFormFields } from '../shared/form-fields';
import { NewVehiclePage } from './pages/new-vehicle-page/new-vehicle-page';
import { VehicleListPage } from './pages/vehicle-list-page/vehicle-list-page';

export const vehicleRoutes: Routes = [
  {
    path: '',
    providers: [provideFormFields()],
    children: [
      { path: '', component: VehicleListPage, title: 'My vehicles · Blablakar' },
      { path: 'new', component: NewVehiclePage, title: 'Add a vehicle · Blablakar' },
    ],
  },
];
