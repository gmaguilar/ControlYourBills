import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { Session } from './session';

/**
 * Añade el token solo a la API propia (/api/**). Si el backend responde 401 a una petición que
 * llevaba token (caducado o no válido), cierra la sesión y lleva a /login.
 */
export const authInterceptor: HttpInterceptorFn = (request, next) => {
  if (!request.url.startsWith('/api/')) {
    return next(request);
  }
  const session = inject(Session);
  const router = inject(Router);
  const token = session.token();
  const sent = token ? request.clone({ setHeaders: { Authorization: `Bearer ${token}` } }) : request;
  return next(sent).pipe(
    catchError((error: unknown) => {
      if (token && error instanceof HttpErrorResponse && error.status === 401) {
        session.clear();
        void router.navigate(['/login']);
      }
      return throwError(() => error);
    }),
  );
};

const MESSAGES: Record<number, string> = {
  0: 'No se puede conectar con el servidor.',
  400: 'Los datos enviados no son válidos.',
  401: 'Tu sesión ha caducado. Vuelve a iniciar sesión.',
  403: 'No tienes permiso para realizar esta operación.',
  404: 'No se ha encontrado el elemento.',
  409: 'La operación entra en conflicto con otros datos.',
  502: 'Un servicio no está disponible. Inténtalo de nuevo en unos minutos.',
  503: 'Un servicio no está disponible. Inténtalo de nuevo en unos minutos.',
};

/**
 * Mensaje en español según el código HTTP (los mensajes de la API están en inglés). Cada página puede
 * concretar algún código, p. ej. `errorText(e, { 409: 'Ya existe una cuenta con ese correo.' })`.
 */
export function errorText(error: unknown, specific: Record<number, string> = {}): string {
  const status = error instanceof HttpErrorResponse ? error.status : -1;
  return specific[status] ?? MESSAGES[status] ?? 'Ha ocurrido un error inesperado.';
}
