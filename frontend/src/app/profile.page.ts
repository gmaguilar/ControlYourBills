import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { UsersService } from './api/users/api/users.service';
import { UserResponse } from './api/users/model/userResponse';
import { errorText } from './http';

@Component({
  selector: 'app-profile-page',
  imports: [CurrencyPipe, DatePipe],
  template: `
    <h1>Mi perfil</h1>
    @if (profile(); as user) {
      <dl>
        <dt>Nombre</dt>
        <dd>{{ user.name }} {{ user.surname }}</dd>
        <dt>Correo</dt>
        <dd>{{ user.email }}</dd>
        <dt>Fecha de alta</dt>
        <dd>{{ user.creationDate | date: 'dd/MM/yyyy' }}</dd>
        <dt>Total gastado</dt>
        <dd>{{ user.qtyWasted | currency: 'EUR' }}</dd>
      </dl>
    }
    @if (error()) {
      <p role="alert">{{ error() }}</p>
    }
  `,
})
export class ProfilePage {
  protected readonly profile = signal<UserResponse | null>(null);
  protected readonly error = signal('');

  constructor() {
    inject(UsersService)
      .getUserProfile()
      .subscribe({
        next: (user) => this.profile.set(user),
        error: (e: unknown) => this.error.set(errorText(e)),
      });
  }
}
