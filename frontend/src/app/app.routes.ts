import { Routes } from '@angular/router';
import { BillNewPage } from './bill-new.page';
import { BillsPage } from './bills.page';
import { CategoriesPage } from './categories.page';
import { LoginPage } from './login.page';
import { ProfilePage } from './profile.page';
import { RegisterPage } from './register.page';
import { authGuard } from './session';

export const routes: Routes = [
  { path: 'login', component: LoginPage },
  { path: 'register', component: RegisterPage },
  { path: 'profile', component: ProfilePage, canActivate: [authGuard] },
  { path: 'bills', component: BillsPage, canActivate: [authGuard] },
  { path: 'bills/new', component: BillNewPage, canActivate: [authGuard] },
  { path: 'categories', component: CategoriesPage, canActivate: [authGuard] },
  { path: '**', redirectTo: 'bills' },
];
