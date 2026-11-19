import { render, USER } from '../testing';
import { ProfilePage } from './profile.page';

describe('ProfilePage', () => {
  it('shows the profile of the authenticated user', async () => {
    const { fixture, el, http } = await render(ProfilePage);
    http.expectOne('/api/users/users/profile').flush(USER);
    fixture.detectChanges();

    expect(el.textContent).toContain('Ana García');
    expect(el.textContent).toContain('ana@example.com');
    expect(el.textContent).toContain('16/11/2026');
    expect(el.textContent).toContain('12.50');
  });

  it('shows an error when the profile cannot be loaded', async () => {
    const { fixture, el, http } = await render(ProfilePage);
    http.expectOne('/api/users/users/profile').flush({}, { status: 503, statusText: 'Service Unavailable' });
    fixture.detectChanges();

    expect(el.querySelector('[role=alert]')?.textContent).toContain('no está disponible');
  });
});
