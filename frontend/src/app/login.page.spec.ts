import { TestBed } from '@angular/core/testing';
import { fill, render, submit, submitButton } from '../testing';
import { LoginPage } from './login.page';
import { Session } from './session';

describe('LoginPage', () => {
  async function renderFilled(email: string, password: string) {
    const page = await render(LoginPage);
    fill(page.fixture, 'input[name=email]', email);
    fill(page.fixture, 'input[name=password]', password);
    return page;
  }

  it('the button stays disabled while the form is invalid', async () => {
    const { fixture } = await renderFilled('not-an-email', '');

    expect(submitButton(fixture).disabled).toBe(true);
  });

  it('logs in, keeps the token and goes to /bills', async () => {
    const { fixture, http, navigate } = await renderFilled('ana@example.com', 'secret-password');
    submit(fixture);

    const request = http.expectOne('/api/users/auth/login');
    expect(request.request.body).toEqual({ email: 'ana@example.com', password: 'secret-password' });
    request.flush({ accessToken: 'jwt', tokenType: 'Bearer', expiresIn: 3600 });

    expect(TestBed.inject(Session).token()).toBe('jwt');
    expect(navigate).toHaveBeenCalledWith(['/bills']);
  });

  it('a 401 shows a Spanish message and stays on the page', async () => {
    const { fixture, el, http, navigate } = await renderFilled('ana@example.com', 'wrong-password');
    submit(fixture);
    http.expectOne('/api/users/auth/login').flush({ code: 401, message: 'Invalid email or password.' }, { status: 401, statusText: 'Unauthorized' });
    fixture.detectChanges();

    expect(el.textContent).toContain('El correo o la contraseña no son correctos.');
    expect(el.textContent).not.toContain('Invalid');
    expect(navigate).not.toHaveBeenCalled();
  });
});
