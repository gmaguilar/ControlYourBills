import { provideHttpClientTesting, HttpTestingController } from '@angular/common/http/testing';
import { Type } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { apiProviders } from './app/app.config';

/** Mismos proveedores HTTP que la aplicación (con el interceptor real) y el backend simulado. */
export function configure(): { http: HttpTestingController; navigate: ReturnType<typeof vi.spyOn> } {
  sessionStorage.clear();
  TestBed.configureTestingModule({ providers: [...apiProviders, provideHttpClientTesting(), provideRouter([])] });
  const navigate = vi.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);
  return { http: TestBed.inject(HttpTestingController), navigate };
}

/** Crea la página y espera a que ngModel escriba los valores iniciales en los campos. */
export async function render<T>(page: Type<T>) {
  const setup = configure();
  const fixture = TestBed.createComponent(page);
  fixture.detectChanges();
  await fixture.whenStable();
  return { ...setup, fixture, el: fixture.nativeElement as HTMLElement };
}

/** Escribe en un input o elige una opción de un select, como lo haría el usuario. */
export function fill(fixture: ComponentFixture<unknown>, selector: string, value: string): void {
  const field = (fixture.nativeElement as HTMLElement).querySelector<HTMLInputElement | HTMLSelectElement>(selector)!;
  field.value = value;
  field.dispatchEvent(new Event(field instanceof HTMLSelectElement ? 'change' : 'input'));
  fixture.detectChanges();
}

export function submitButton(fixture: ComponentFixture<unknown>): HTMLButtonElement {
  return (fixture.nativeElement as HTMLElement).querySelector<HTMLButtonElement>('button[type=submit]')!;
}

export function submit(fixture: ComponentFixture<unknown>): void {
  (fixture.nativeElement as HTMLElement).querySelector('form')!.dispatchEvent(new Event('submit'));
  fixture.detectChanges();
}

export const USER = {
  userId: '123e4567-e89b-12d3-a456-426614174000',
  name: 'Ana',
  surname: 'García',
  email: 'ana@example.com',
  group: 'USER',
  creationDate: '2026-11-16T10:00:00Z',
  budget: 0,
  qtyWasted: 12.5,
};

export function category(id: string, name: string) {
  return {
    categoryId: id,
    name,
    description: '',
    createdAt: '2026-11-16T10:00:00Z',
    userId: USER.userId,
    isActive: true,
    isMain: true,
    categoryMainId: null,
  };
}

export function bill(id: string, description: string, categoryId: string, quantity = 1.5) {
  return {
    billId: id,
    userId: USER.userId,
    quantity,
    description,
    categoryId,
    status: 'PENDIENTE',
    paymentMethod: 'EFECTIVO',
    shared: false,
    partaker: null,
    creationDate: '2026-11-16T10:00:00Z',
    updateDate: '2026-11-16T10:00:00Z',
    deleteDate: null,
    isActive: true,
  };
}

export const CONFLICT = { status: 409, statusText: 'Conflict' };
