import { Routes } from '@angular/router';
import { loggedInGuard, loggedOutGuard } from './core/auth/guards';

export const routes: Routes = [
  {
    path: 'vehicles',
    canActivate: [loggedInGuard],
    loadChildren: () => import('./vehicle/vehicle.routes').then((m) => m.vehicleRoutes),
  },
  {
    path: 'trips',
    canActivate: [loggedInGuard],
    loadChildren: () => import('./trip/trip.routes').then((m) => m.tripRoutes),
  },
  {
    path: '',
    pathMatch: 'full',
    loadChildren: () => import('./home/home.routes').then((m) => m.homeRoutes),
  },
  {
    path: '',
    canActivate: [loggedOutGuard],
    loadChildren: () => import('./user/user.routes').then((m) => m.userRoutes),
  },
  {
    path: '**',
    title: 'Page not found · Blablakar',
    loadComponent: () =>
      import('./home/pages/not-found-page/not-found-page').then((m) => m.NotFoundPage),
  },
];
