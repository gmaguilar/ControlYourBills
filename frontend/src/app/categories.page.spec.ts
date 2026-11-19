import { CONFLICT, category, fill, render, submit } from '../testing';
import { CategoriesPage } from './categories.page';

const FOOD = '11111111-1111-1111-1111-111111111111';
const HOME = '22222222-2222-2222-2222-222222222222';
const URL = '/api/categories/category';

describe('CategoriesPage', () => {
  async function renderWithList() {
    const page = await render(CategoriesPage);
    page.http.expectOne(URL).flush([category(FOOD, 'Comida'), category(HOME, 'Casa')]);
    page.fixture.detectChanges();
    return page;
  }

  afterEach(() => vi.restoreAllMocks());

  it('lists the active categories', async () => {
    const { el } = await renderWithList();

    const items = el.querySelectorAll('li');
    expect(items.length).toBe(2);
    expect(items[0].textContent).toContain('Comida');
  });

  it('creates a main category and reloads the list', async () => {
    const { fixture, http } = await renderWithList();
    fill(fixture, 'input[name=name]', ' Ocio ');
    fill(fixture, 'input[name=description]', 'Cine');
    submit(fixture);

    const request = http.expectOne((r) => r.method === 'POST' && r.url === URL);
    expect(request.request.body).toEqual({ name: 'Ocio', description: 'Cine', isMain: true });
    request.flush(category('33333333-3333-3333-3333-333333333333', 'Ocio'), { status: 201, statusText: 'Created' });

    http.expectOne((r) => r.method === 'GET' && r.url === URL).flush([]);
  });

  it('a 409 on create explains that the name already exists', async () => {
    const { fixture, el, http } = await renderWithList();
    fill(fixture, 'input[name=name]', 'Comida');
    submit(fixture);
    http.expectOne((r) => r.method === 'POST').flush({ code: 409, message: 'x' }, CONFLICT);
    fixture.detectChanges();

    expect(el.textContent).toContain('Ya tienes una categoría con ese nombre.');
  });

  it('deactivates a category after confirming and reloads the list', async () => {
    vi.spyOn(window, 'confirm').mockReturnValue(true);
    const { el, http } = await renderWithList();
    el.querySelector<HTMLButtonElement>('li button')!.click();

    http.expectOne((r) => r.method === 'DELETE' && r.url === `${URL}/${FOOD}`).flush({ ...category(FOOD, 'Comida'), isActive: false });
    http.expectOne((r) => r.method === 'GET' && r.url === URL).flush([category(HOME, 'Casa')]);
  });

  it('does nothing when the confirmation is cancelled', async () => {
    vi.spyOn(window, 'confirm').mockReturnValue(false);
    const { el, http } = await renderWithList();
    el.querySelector<HTMLButtonElement>('li button')!.click();

    http.expectNone((r) => r.method === 'DELETE');
  });

  it('a 409 on deactivate explains that it still has bills or subcategories', async () => {
    vi.spyOn(window, 'confirm').mockReturnValue(true);
    const { fixture, el, http } = await renderWithList();
    el.querySelector<HTMLButtonElement>('li button')!.click();
    http.expectOne((r) => r.method === 'DELETE').flush({ code: 409, message: 'x' }, CONFLICT);
    fixture.detectChanges();

    expect(el.textContent).toContain('No se puede desactivar: tiene gastos o subcategorías activos.');
  });
});
