import { bill, category, fill, render, submit, submitButton } from '../testing';
import { BillNewPage } from './bill-new.page';

const FOOD = '11111111-1111-1111-1111-111111111111';

describe('BillNewPage', () => {
  async function renderWithCategories(categories = [category(FOOD, 'Comida')]) {
    const page = await render(BillNewPage);
    page.http.expectOne('/api/categories/category').flush(categories);
    page.fixture.detectChanges();
    return page;
  }

  function fillForm(fixture: Awaited<ReturnType<typeof render>>['fixture'], quantity: string) {
    fill(fixture, 'input[name=quantity]', quantity);
    fill(fixture, 'input[name=description]', ' Compra semanal ');
    fill(fixture, 'select[name=categoryId]', FOOD);
    fill(fixture, 'select[name=paymentMethod]', 'TARJETA');
  }

  it('creates the bill without userId and goes back to the list', async () => {
    const { fixture, http, navigate } = await renderWithCategories();
    fillForm(fixture, '12.5');
    submit(fixture);

    const request = http.expectOne('/api/bills/bill');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({
      quantity: 12.5,
      description: 'Compra semanal',
      categoryId: FOOD,
      paymentMethod: 'TARJETA',
    });
    request.flush(bill('b1', 'Compra semanal', FOOD, 12.5), { status: 201, statusText: 'Created' });

    expect(navigate).toHaveBeenCalledWith(['/bills']);
  });

  it('an amount with more than two decimals, or zero, keeps the button disabled', async () => {
    const { fixture } = await renderWithCategories();
    fillForm(fixture, '1.555');
    expect(submitButton(fixture).disabled).toBe(true);

    fill(fixture, 'input[name=quantity]', '0');
    expect(submitButton(fixture).disabled).toBe(true);

    fill(fixture, 'input[name=quantity]', '1.55');
    expect(submitButton(fixture).disabled).toBe(false);
  });

  it('without categories points to the categories page', async () => {
    const { el } = await renderWithCategories([]);

    expect(el.querySelector('a[href="/categories"]')).not.toBeNull();
  });

  it('a 400 explains that the data or the category are not valid', async () => {
    const { fixture, el, http } = await renderWithCategories();
    fillForm(fixture, '12.5');
    submit(fixture);
    http.expectOne('/api/bills/bill').flush({ code: 400, message: 'x' }, { status: 400, statusText: 'Bad Request' });
    fixture.detectChanges();

    expect(el.textContent).toContain('la categoría ya no está disponible');
  });
});
