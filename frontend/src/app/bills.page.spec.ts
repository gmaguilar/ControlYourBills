import { TestRequest } from '@angular/common/http/testing';
import { bill, category, render } from '../testing';
import { BillsPage } from './bills.page';

const FOOD = '11111111-1111-1111-1111-111111111111';
const GONE = '99999999-9999-9999-9999-999999999999';

describe('BillsPage', () => {
  const isBillList = (page: number) => (r: { url: string; params: { get(name: string): string | null } }) =>
    r.url === '/api/bills/bill' && r.params.get('page') === String(page);

  it('lists the bills with the category name, and "(desactivada)" for inactive categories', async () => {
    const { fixture, el, http } = await render(BillsPage);
    const request: TestRequest = http.expectOne(isBillList(0));
    expect(request.request.params.get('size')).toBe('100');
    expect(request.request.params.has('userId')).toBe(false);
    request.flush([bill('b1', 'Compra semanal', FOOD, 42.1), bill('b2', 'Antiguo', GONE)]);
    http.expectOne('/api/categories/category').flush([category(FOOD, 'Comida')]);
    fixture.detectChanges();

    const rows = el.querySelectorAll('tbody tr');
    expect(rows.length).toBe(2);
    expect(rows[0].textContent).toContain('Compra semanal');
    expect(rows[0].textContent).toContain('Comida');
    expect(rows[0].textContent).toContain('42.10');
    expect(rows[1].textContent).toContain('(desactivada)');
  });

  it('asks for the next page while pages come full, so every bill is shown', async () => {
    const { fixture, el, http } = await render(BillsPage);
    const fullPage = Array.from({ length: 100 }, (_, i) => bill(`a${i}`, `Gasto ${i}`, FOOD));
    http.expectOne(isBillList(0)).flush(fullPage);
    http.expectOne(isBillList(1)).flush([bill('last', 'Último', FOOD)]);
    http.expectOne('/api/categories/category').flush([category(FOOD, 'Comida')]);
    http.verify();
    fixture.detectChanges();

    expect(el.querySelectorAll('tbody tr').length).toBe(101);
  });

  it('says so when there are no bills', async () => {
    const { fixture, el, http } = await render(BillsPage);
    http.expectOne(isBillList(0)).flush([]);
    http.expectOne('/api/categories/category').flush([]);
    fixture.detectChanges();

    expect(el.textContent).toContain('Todavía no tienes gastos.');
  });
});
