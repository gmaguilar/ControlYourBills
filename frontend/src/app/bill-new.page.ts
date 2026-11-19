import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { BillService } from './api/bills/api/bill.service';
import { PaymentMethod } from './api/bills/model/paymentMethod';
import { CategoryService } from './api/categories/api/category.service';
import { Category } from './api/categories/model/category';
import { errorText } from './http';

@Component({
  selector: 'app-bill-new-page',
  imports: [FormsModule, RouterLink],
  template: `
    <h1>Nuevo gasto</h1>
    @if (categories()?.length === 0) {
      <p>Antes necesitas una categoría: créala en <a routerLink="/categories">Categorías</a>.</p>
    }
    <form #form="ngForm" (ngSubmit)="submit()">
      <p>
        <label>Importe (€)
          <input type="number" name="quantity" [(ngModel)]="quantity" required min="0.01" step="0.01"
                 pattern="^\\d+(\\.\\d{1,2})?$" />
        </label>
      </p>
      <p><label>Descripción <input name="description" [(ngModel)]="description" required maxlength="255" /></label></p>
      <p>
        <label>Categoría
          <select name="categoryId" [(ngModel)]="categoryId" required>
            <option value="">-- elige --</option>
            @for (category of categories(); track category.categoryId) {
              <option [value]="category.categoryId">{{ category.name }}</option>
            }
          </select>
        </label>
      </p>
      <p>
        <label>Forma de pago
          <select name="paymentMethod" [(ngModel)]="paymentMethod" required>
            @for (method of paymentMethods; track method) {
              <option [value]="method">{{ method }}</option>
            }
          </select>
        </label>
      </p>
      <button type="submit" [disabled]="form.invalid">Guardar</button>
    </form>
    @if (error()) {
      <p role="alert">{{ error() }}</p>
    }
  `,
})
export class BillNewPage {
  private readonly billsApi = inject(BillService);
  private readonly router = inject(Router);

  protected readonly paymentMethods = Object.values(PaymentMethod);
  protected readonly categories = signal<Category[] | null>(null);
  protected readonly error = signal('');

  protected quantity: number | null = null;
  protected description = '';
  protected categoryId = '';
  protected paymentMethod: PaymentMethod = PaymentMethod.Efectivo;

  constructor() {
    inject(CategoryService)
      .getAllCategories()
      .subscribe({
        next: (list) => this.categories.set(list),
        error: (e: unknown) => this.error.set(errorText(e)),
      });
  }

  submit(): void {
    const billRequest = {
      quantity: this.quantity!,
      description: this.description.trim(),
      categoryId: this.categoryId,
      paymentMethod: this.paymentMethod,
    };
    this.billsApi.createBill(billRequest).subscribe({
      next: () => void this.router.navigate(['/bills']),
      error: (e: unknown) =>
        this.error.set(errorText(e, { 400: 'Los datos no son válidos o la categoría ya no está disponible.' })),
    });
  }
}
