import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { SITE_NOTICE } from '../../../shared/site-notice';
import { Toolbar } from './toolbar';

const sel = (id: string): string => `[data-testid=${JSON.stringify(id)}]`;

function render(notice?: readonly string[]): HTMLElement {
  const providers = notice ? [provideRouter([]), { provide: SITE_NOTICE, useValue: notice }] : [provideRouter([])];
  TestBed.configureTestingModule({ imports: [Toolbar], providers });
  const fixture = TestBed.createComponent(Toolbar);
  fixture.detectChanges();
  return fixture.nativeElement as HTMLElement;
}

describe('Toolbar', () => {
  it('renders the two edition tabs and the logo', () => {
    const el = render();
    expect(Array.from(el.querySelectorAll(sel('layout.tab'))).map((a) => a.textContent?.trim())).toEqual(['Tecnolog\u00eda', 'Negocio']);
    expect(el.querySelector(sel('layout.logo'))?.textContent?.trim()).toBe('IA Runway');
  });

  it('hides the notice bar when SITE_NOTICE is empty', () => {
    const el = render();
    expect(el.querySelector(sel('layout.notice'))).toBeNull();
  });

  it('renders one labelled item per notice text', () => {
    const el = render(['Semana', '6 novedades', 'Actualizado']);
    const bar = el.querySelector(sel('layout.notice'))!;
    expect(bar.tagName).toBe('UL');
    expect(bar.getAttribute('aria-label')).toBeTruthy();
    expect(Array.from(bar.querySelectorAll('li')).map((li) => li.textContent?.trim())).toEqual(['Semana', '6 novedades', 'Actualizado']);
  });
});
