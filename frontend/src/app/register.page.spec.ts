import { CONFLICT, fill, render, submit, submitButton, USER } from '../testing';
import { RegisterPage } from './register.page';

describe('RegisterPage', () => {
  async function renderFilled(password: string) {
    const page = await render(RegisterPage);
    fill(page.fixture, 'input[name=name]', ' Ana ');
    fill(page.fixture, 'input[name=surname]', 'García');
    fill(page.fixture, 'input[name=email]', 'ana@example.com');
    fill(page.fixture, 'input[name=password]', password);
    return page;
  }

  it('a password shorter than 8 characters keeps the button disabled', async () => {
    const { fixture } = await renderFilled('short');

    expect(submitButton(fixture).disabled).toBe(true);
  });

  it('creates the account and offers to log in', async () => {
    const { fixture, el, http } = await renderFilled('secret-password');
    submit(fixture);

    const request = http.expectOne('/api/users/users');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({ name: 'Ana', surname: 'García', email: 'ana@example.com', password: 'secret-password' });
    request.flush(USER, { status: 201, statusText: 'Created' });
    fixture.detectChanges();

    expect(el.textContent).toContain('Cuenta creada');
    expect(el.querySelector('a[href="/login"]')).not.toBeNull();
  });

  it('a 409 explains that the email is already registered', async () => {
    const { fixture, el, http } = await renderFilled('secret-password');
    submit(fixture);
    http.expectOne('/api/users/users').flush({ code: 409, message: 'x' }, CONFLICT);
    fixture.detectChanges();

    expect(el.textContent).toContain('Ya existe una cuenta con ese correo.');
  });
});
