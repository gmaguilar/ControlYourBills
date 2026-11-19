import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { ApplicationConfig, provideZoneChangeDetection } from '@angular/core';
import { provideRouter } from '@angular/router';
import { provideApi as provideBillsApi } from './api/bills/provide-api';
import { provideApi as provideCategoriesApi } from './api/categories/provide-api';
import { provideApi as provideUsersApi } from './api/users/provide-api';
import { routes } from './app.routes';
import { authInterceptor } from './http';

export const apiProviders = [
  provideHttpClient(withInterceptors([authInterceptor])),
  provideUsersApi('/api/users'),
  provideBillsApi('/api/bills'),
  provideCategoriesApi('/api/categories'),
];

export const appConfig: ApplicationConfig = {
  providers: [provideZoneChangeDetection({ eventCoalescing: true }), provideRouter(routes), ...apiProviders],
};
