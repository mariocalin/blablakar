import { Routes } from '@angular/router';
import { provideFormFields } from '../shared/form-fields';
import { LoginPage } from './pages/login-page/login-page';
import { RegisterPage } from './pages/register-page/register-page';

export const userRoutes: Routes = [
  {
    path: '',
    providers: [provideFormFields()],
    children: [
      { path: 'login', component: LoginPage, title: 'Log in · Blablakar' },
      { path: 'register', component: RegisterPage, title: 'Create account · Blablakar' },
    ],
  },
];
