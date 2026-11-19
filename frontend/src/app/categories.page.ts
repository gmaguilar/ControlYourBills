import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CategoryService } from './api/categories/api/category.service';
import { Category } from './api/categories/model/category';
import { errorText } from './http';

@Component({
  selector: 'app-categories-page',
  imports: [FormsModule],
  template: `
    <h1>Categorías</h1>

    <h2>Nueva categoría</h2>
    <form #form="ngForm" (ngSubmit)="create()">
      <p><label>Nombre <input name="name" [(ngModel)]="name" required maxlength="100" /></label></p>
      <p><label>Descripción <input name="description" [(ngModel)]="description" maxlength="255" /></label></p>
      <button type="submit" [disabled]="form.invalid">Crear</button>
    </form>
    @if (error()) {
      <p role="alert">{{ error() }}</p>
    }

    <h2>Mis categorías</h2>
    <ul>
      @for (category of categories(); track category.categoryId) {
        <li>
          {{ category.name }}
          @if (category.description) {
            ({{ category.description }})
          }
          <button type="button" (click)="deactivate(category)">Desactivar</button>
        </li>
      } @empty {
        <li>Todavía no tienes categorías.</li>
      }
    </ul>
  `,
})
export class CategoriesPage {
  private readonly api = inject(CategoryService);

  protected readonly categories = signal<Category[]>([]);
  protected readonly error = signal('');
  protected name = '';
  protected description = '';

  constructor() {
    this.load();
  }

  create(): void {
    this.error.set('');
    const categoryRequest = { name: this.name.trim(), description: this.description.trim(), isMain: true };
    this.api.createCategory(categoryRequest).subscribe({
      next: () => {
        this.name = '';
        this.description = '';
        this.load();
      },
      error: (e: unknown) => this.error.set(errorText(e, { 409: 'Ya tienes una categoría con ese nombre.' })),
    });
  }

  deactivate(category: Category): void {
    if (!confirm(`¿Desactivar la categoría «${category.name}»?`)) {
      return;
    }
    this.error.set('');
    this.api.deleteCategoryById(category.categoryId).subscribe({
      next: () => this.load(),
      error: (e: unknown) =>
        this.error.set(errorText(e, { 409: 'No se puede desactivar: tiene gastos o subcategorías activos.' })),
    });
  }

  private load(): void {
    this.api.getAllCategories().subscribe({
      next: (list) => this.categories.set(list),
      error: (e: unknown) => this.error.set(errorText(e)),
    });
  }
}
