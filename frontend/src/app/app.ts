import { Component, inject } from '@angular/core';
import { Router, RouterLink, RouterOutlet } from '@angular/router';
import { AuthenticationService } from './api/users/api/authentication.service';
import { Session } from './session';

@Component({
  selector: 'app-root',
  imports: [RouterLink, RouterOutlet],
  template: `
    <nav>
      @if (session.token()) {
        <a routerLink="/bills">Mis gastos</a> |
        <a routerLink="/bills/new">Nuevo gasto</a> |
        <a routerLink="/categories">Categorías</a> |
        <a routerLink="/profile">Mi perfil</a> |
        <button type="button" (click)="logout()">Cerrar sesión</button>
      } @else {
        <a routerLink="/login">Iniciar sesión</a> |
        <a routerLink="/register">Registrarse</a>
      }
    </nav>
    <hr />
    <router-outlet />
  `,
})
export class App {
  protected readonly session = inject(Session);
  private readonly authApi = inject(AuthenticationService);
  private readonly router = inject(Router);

  logout(): void {
    this.authApi.logout().subscribe({ error: () => undefined });
    this.session.clear();
    void this.router.navigate(['/login']);
  }
}
