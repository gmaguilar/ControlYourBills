import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { configure } from '../testing';
import { errorText } from './http';
import { Session } from './session';

describe('authInterceptor', () => {
  let setup: ReturnType<typeof configure>;
  let client: HttpClient;

  beforeEach(() => {
    setup = configure();
    client = TestBed.inject(HttpClient);
  });

  it('adds the token only to /api/** calls', () => {
    TestBed.inject(Session).start('token-1');
    client.get('/api/bills/bill').subscribe();
    client.get('https://example.com/other').subscribe();

    expect(setup.http.expectOne('/api/bills/bill').request.headers.get('Authorization')).toBe('Bearer token-1');
    expect(setup.http.expectOne('https://example.com/other').request.headers.has('Authorization')).toBe(false);
  });

  it('without a session sends no Authorization header', () => {
    client.get('/api/bills/bill').subscribe();

    expect(setup.http.expectOne('/api/bills/bill').request.headers.has('Authorization')).toBe(false);
  });

  it('a 401 with a token closes the session and goes to /login', () => {
    TestBed.inject(Session).start('expired');
    client.get('/api/bills/bill').subscribe({ error: () => undefined });
    setup.http.expectOne('/api/bills/bill').flush({ code: 401, message: 'x' }, { status: 401, statusText: 'Unauthorized' });

    expect(TestBed.inject(Session).token()).toBeNull();
    expect(setup.navigate).toHaveBeenCalledWith(['/login']);
  });

  it('a 401 without a token (failed login) does not navigate', () => {
    client.post('/api/users/auth/login', {}).subscribe({ error: () => undefined });
    setup.http.expectOne('/api/users/auth/login').flush({}, { status: 401, statusText: 'Unauthorized' });

    expect(setup.navigate).not.toHaveBeenCalled();
  });
});

describe('errorText', () => {
  const error = (status: number) => new HttpErrorResponse({ status });

  it('translates by HTTP status', () => {
    expect(errorText(error(0))).toBe('No se puede conectar con el servidor.');
    expect(errorText(error(400))).toBe('Los datos enviados no son válidos.');
    expect(errorText(error(503))).toContain('no está disponible');
  });

  it('a page can make a status more specific', () => {
    expect(errorText(error(409), { 409: 'Ya existe.' })).toBe('Ya existe.');
    expect(errorText(error(400), { 409: 'Ya existe.' })).toBe('Los datos enviados no son válidos.');
  });

  it('anything else gets a generic message', () => {
    expect(errorText(error(418))).toBe('Ha ocurrido un error inesperado.');
    expect(errorText(new Error('boom'))).toBe('Ha ocurrido un error inesperado.');
  });
});
