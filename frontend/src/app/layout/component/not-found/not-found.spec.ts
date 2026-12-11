import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { NotFound } from './not-found';

const sel = (id: string): string => `[data-testid=${JSON.stringify(id)}]`;

describe('NotFound', () => {
  let el: HTMLElement;

  beforeEach(() => {
    TestBed.configureTestingModule({ imports: [NotFound], providers: [provideRouter([])] });
    const fixture = TestBed.createComponent(NotFound);
    fixture.detectChanges();
    el = fixture.nativeElement as HTMLElement;
  });

  it('renders a single h1 and an explanatory text', () => {
    expect(el.querySelectorAll('h1').length).toBe(1);
    expect(el.querySelector('h1')?.textContent?.trim().length).toBeGreaterThan(0);
    expect(el.querySelector('.not-found__text')?.textContent?.trim().length).toBeGreaterThan(0);
  });

  it('hides the decorative 404 code from assistive technology', () => {
    expect(el.querySelector('.not-found__code')?.getAttribute('aria-hidden')).toBe('true');
  });

  it('links back to the tech edition', () => {
    const link = el.querySelector(sel('layout.not-found-home')) as HTMLAnchorElement;
    expect(link.getAttribute('href')).toMatch(/\/tecnologia$/);
  });
});
