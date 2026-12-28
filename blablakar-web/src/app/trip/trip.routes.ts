import { Routes } from '@angular/router';
import { provideFormFields } from '../shared/form-fields';
import { NewTripPage } from './pages/new-trip-page/new-trip-page';

export const tripRoutes: Routes = [
  {
    path: '',
    providers: [provideFormFields()],
    children: [{ path: 'new', component: NewTripPage, title: 'Publish a trip · Blablakar' }],
  },
];
