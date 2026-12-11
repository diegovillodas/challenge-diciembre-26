import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { APP_NAME } from '../../../core/page-title.strategy';
import { MainLayout } from './main-layout';

const sel = (id: string): string => `[data-testid=${JSON.stringify(id)}]`;

describe('MainLayout', () => {
  let fixture: ComponentFixture<MainLayout>;
  let el: HTMLElement;

  beforeEach(() => {
    TestBed.configureTestingModule({ imports: [MainLayout], providers: [provideRouter([])] });
    fixture = TestBed.createComponent(MainLayout);
    fixture.detectChanges();
    el = fixture.nativeElement as HTMLElement;
  });

  it('renders header with toolbar, a focusable main and a footer', () => {
    expect(el.querySelector('header app-toolbar')).not.toBeNull();
    const main = el.querySelector('main')!;
    expect(main.id).toBe('main-content');
    expect(main.getAttribute('tabindex')).toBe('-1');
    expect(main.querySelector('router-outlet')).not.toBeNull();
    expect(el.querySelector('footer')?.textContent).toContain(APP_NAME);
  });

  it('puts the skip button first and moves focus to main', () => {
    const skip = el.querySelector(sel('layout.skip')) as HTMLButtonElement;
    expect(el.firstElementChild).toBe(skip);
    skip.click();
    expect(document.activeElement).toBe(el.querySelector('main'));
  });
});
