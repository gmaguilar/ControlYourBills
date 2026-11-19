import { TestBed } from '@angular/core/testing';
import { ActivatedRouteSnapshot, RouterStateSnapshot, UrlTree } from '@angular/router';
import { configure } from '../testing';
import { authGuard, Session } from './session';

describe('Session', () => {
  beforeEach(() => {
    configure();
    localStorage.clear();
  });

  it('keeps the token in memory and sessionStorage, never in localStorage', () => {
    TestBed.inject(Session).start('token-1');

    expect(TestBed.inject(Session).token()).toBe('token-1');
    expect(sessionStorage.getItem('controlbills.token')).toBe('token-1');
    expect(localStorage.length).toBe(0);
  });

  it('recovers the token after reloading the tab', () => {
    sessionStorage.setItem('controlbills.token', 'stored');

    expect(new Session().token()).toBe('stored');
  });

  it('clear removes the token everywhere', () => {
    const session = TestBed.inject(Session);
    session.start('token-1');
    session.clear();

    expect(session.token()).toBeNull();
    expect(sessionStorage.getItem('controlbills.token')).toBeNull();
  });
});

describe('authGuard', () => {
  const runGuard = () =>
    TestBed.runInInjectionContext(() => authGuard({} as ActivatedRouteSnapshot, {} as RouterStateSnapshot));

  beforeEach(() => configure());

  it('without a session redirects to /login', () => {
    const result = runGuard();

    expect(result).toBeInstanceOf(UrlTree);
    expect((result as UrlTree).toString()).toBe('/login');
  });

  it('with a session lets the user in', () => {
    TestBed.inject(Session).start('token-1');

    expect(runGuard()).toBe(true);
  });
});
