import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { UsersService } from './api/users/api/users.service';
import { errorText } from './http';

@Component({
  selector: 'app-register-page',
  imports: [FormsModule, RouterLink],
  template: `
    <h1>Crear cuenta</h1>
    @if (created()) {
      <p>Cuenta creada. Ya puedes <a routerLink="/login">iniciar sesión</a>.</p>
    } @else {
      <form #form="ngForm" (ngSubmit)="submit()">
        <p><label>Nombre <input name="name" [(ngModel)]="name" required maxlength="100" /></label></p>
        <p><label>Apellidos <input name="surname" [(ngModel)]="surname" required maxlength="100" /></label></p>
        <p><label>Correo <input type="email" name="email" [(ngModel)]="email" required email maxlength="254" /></label></p>
        <p>
          <label>Contraseña (8 a 72 caracteres)
            <input type="password" name="password" [(ngModel)]="password" required minlength="8" maxlength="72" />
          </label>
        </p>
        <button type="submit" [disabled]="form.invalid">Registrarme</button>
      </form>
    }
    @if (error()) {
      <p role="alert">{{ error() }}</p>
    }
  `,
})
export class RegisterPage {
  private readonly usersApi = inject(UsersService);

  protected name = '';
  protected surname = '';
  protected email = '';
  protected password = '';
  protected readonly created = signal(false);
  protected readonly error = signal('');

  submit(): void {
    const user = {
      name: this.name.trim(),
      surname: this.surname.trim(),
      email: this.email.trim(),
      password: this.password,
    };
    this.usersApi.createUser(user).subscribe({
      next: () => {
        this.error.set('');
        this.created.set(true);
      },
      error: (e: unknown) => this.error.set(errorText(e, { 409: 'Ya existe una cuenta con ese correo.' })),
    });
  }
}
