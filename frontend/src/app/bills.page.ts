import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { EMPTY, expand, forkJoin, reduce } from 'rxjs';
import { BillService } from './api/bills/api/bill.service';
import { Bill } from './api/bills/model/bill';
import { CategoryService } from './api/categories/api/category.service';
import { errorText } from './http';

const PAGE_SIZE = 100;

@Component({
  selector: 'app-bills-page',
  imports: [CurrencyPipe, DatePipe, RouterLink],
  template: `
    <h1>Mis gastos</h1>
    <p><a routerLink="/bills/new">Nuevo gasto</a></p>
    @if (bills(); as list) {
      <table>
        <thead>
          <tr><th>Fecha</th><th>Descripción</th><th>Categoría</th><th>Pago</th><th>Importe</th></tr>
        </thead>
        <tbody>
          @for (bill of list; track bill.billId) {
            <tr>
              <td>{{ bill.creationDate | date: 'dd/MM/yyyy' }}</td>
              <td>{{ bill.description }}</td>
              <td>{{ categoryNames().get(bill.categoryId) ?? '(desactivada)' }}</td>
              <td>{{ bill.paymentMethod }}</td>
              <td>{{ bill.quantity | currency: 'EUR' }}</td>
            </tr>
          } @empty {
            <tr><td colspan="5">Todavía no tienes gastos.</td></tr>
          }
        </tbody>
      </table>
    }
    @if (error()) {
      <p role="alert">{{ error() }}</p>
    }
  `,
})
export class BillsPage {
  private readonly billsApi = inject(BillService);

  protected readonly bills = signal<Bill[] | null>(null);
  protected readonly categoryNames = signal(new Map<string, string>());
  protected readonly error = signal('');

  constructor() {
    // listBill está paginado: se piden páginas hasta que llega una incompleta.
    const allBills = this.page(0).pipe(
      expand((list, index) => (list.length === PAGE_SIZE ? this.page(index + 1) : EMPTY)),
      reduce((all, list) => all.concat(list), [] as Bill[]),
    );
    forkJoin({ bills: allBills, categories: inject(CategoryService).getAllCategories() }).subscribe({
      next: ({ bills, categories }) => {
        this.categoryNames.set(new Map(categories.map((c) => [c.categoryId, c.name])));
        this.bills.set(bills);
      },
      error: (e: unknown) => this.error.set(errorText(e)),
    });
  }

  private page(page: number) {
    return this.billsApi.listBill(
      undefined, undefined, undefined, undefined, undefined, undefined, // userId … finalDate
      undefined, undefined, undefined, undefined, undefined, // quantityMin … isActive
      page,
      PAGE_SIZE,
    );
  }
}
