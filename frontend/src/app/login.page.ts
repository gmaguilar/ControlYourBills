import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthenticationService } from './api/users/api/authentication.service';
import { errorText } from './http';
import { Session } from './session';

@Component({
  selector: 'app-login-page',
  imports: [FormsModule],
  template: `
    <h1>Iniciar sesión</h1>
    <form #form="ngForm" (ngSubmit)="submit()">
      <p><label>Correo <input type="email" name="email" [(ngModel)]="email" required email /></label></p>
      <p><label>Contraseña <input type="password" name="password" [(ngModel)]="password" required /></label></p>
      <button type="submit" [disabled]="form.invalid">Entrar</button>
    </form>
    @if (error()) {
      <p role="alert">{{ error() }}</p>
    }
  `,
})
export class LoginPage {
  private readonly authApi = inject(AuthenticationService);
  private readonly session = inject(Session);
  private readonly router = inject(Router);

  protected email = '';
  protected password = '';
  protected readonly error = signal('');

  submit(): void {
    this.authApi.login({ email: this.email.trim(), password: this.password }).subscribe({
      next: (response) => {
        this.session.start(response.accessToken);
        void this.router.navigate(['/bills']);
      },
      error: (e: unknown) => this.error.set(errorText(e, { 401: 'El correo o la contraseña no son correctos.' })),
    });
  }
}
