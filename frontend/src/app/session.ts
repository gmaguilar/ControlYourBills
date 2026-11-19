import { Injectable, inject, signal } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';

const KEY = 'controlbills.token';


@Injectable({ providedIn: 'root' })
export class Session {
  readonly token = signal<string | null>(storage(() => sessionStorage.getItem(KEY)) ?? null);

  start(token: string): void {
    this.token.set(token);
    storage(() => sessionStorage.setItem(KEY, token));
  }

  clear(): void {
    this.token.set(null);
    storage(() => sessionStorage.removeItem(KEY));
  }
}

function storage<T>(action: () => T): T | undefined {
  try {
    return action();
  } catch {
    return undefined;
  }
}

export const authGuard: CanActivateFn = () =>
  inject(Session).token() ? true : inject(Router).createUrlTree(['/login']);
