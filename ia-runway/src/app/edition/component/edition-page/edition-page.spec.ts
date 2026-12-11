import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';
import { BUSINESS_EDITION } from '../../service/business-edition.data';
import { EditionService } from '../../service/edition.service';
import { TECH_EDITION } from '../../service/tech-edition.data';
import { EditionPage } from './edition-page';

const sel = (id: string): string => `[data-testid=${JSON.stringify(id)}]`;
const all = (el: HTMLElement, id: string): HTMLElement[] => Array.from(el.querySelectorAll<HTMLElement>(sel(id)));
const key = (k: string): KeyboardEvent => new KeyboardEvent('keydown', { key: k, bubbles: true });

async function create(edition: unknown): Promise<{ fixture: ComponentFixture<EditionPage>; el: HTMLElement }> {
  TestBed.configureTestingModule({
    imports: [EditionPage],
    providers: [EditionService, { provide: ActivatedRoute, useValue: { snapshot: { data: { edition } } } }],
  });
  const fixture = TestBed.createComponent(EditionPage);
  fixture.detectChanges();
  await fixture.whenStable();
  return { fixture, el: fixture.nativeElement as HTMLElement };
}

async function update(fixture: ComponentFixture<EditionPage>): Promise<void> {
  fixture.detectChanges();
  await fixture.whenStable();
}

const detailTitle = (el: HTMLElement): string | undefined => el.querySelector(sel('edition.detail'))?.querySelector('h2')?.textContent?.trim();
const chip = (el: HTMLElement, text: string): HTMLElement => all(el, 'edition.filter').find((b) => b.textContent?.trim() === text)!;

describe('EditionPage', () => {
  it('renders the business edition with two columns by default', async () => {
    const { el } = await create('business');
    expect(el.querySelector('h1')?.textContent).toContain(BUSINESS_EDITION.copy.title);
    expect(all(el, 'edition.look').length).toBe(BUSINESS_EDITION.items.length);
    expect(el.querySelector('.rack')!.classList.contains('rack--2')).toBeTrue();
  });

  it('falls back to the tech edition for an unknown key', async () => {
    const { el } = await create('otra');
    expect(el.querySelector('h1')?.textContent).toContain(TECH_EDITION.copy.title);
    expect(all(el, 'edition.look').length).toBe(TECH_EDITION.items.length);
  });

  it('filters by tag and resets with Todas', async () => {
    const { fixture, el } = await create('business');
    chip(el, 'Riesgo').click();
    await update(fixture);
    expect(all(el, 'edition.look').length).toBe(1);
    expect(chip(el, 'Riesgo').getAttribute('aria-pressed')).toBe('true');
    chip(el, 'Todas').click();
    await update(fixture);
    expect(all(el, 'edition.look').length).toBe(BUSINESS_EDITION.items.length);
  });

  it('switches density between three columns and the row layout', async () => {
    const { fixture, el } = await create('tech');
    all(el, 'edition.density')[2].click();
    await update(fixture);
    expect(el.querySelector('.rack')!.classList.contains('rack--3')).toBeTrue();
    all(el, 'edition.density')[0].click();
    await update(fixture);
    expect(el.querySelectorAll('.look--row').length).toBe(TECH_EDITION.items.length);
  });

  it('opens the detail, steps circularly and returns focus on close', async () => {
    const { fixture, el } = await create('tech');
    const items = TECH_EDITION.items;
    const opener = all(el, 'edition.open-detail')[0];
    opener.click();
    await update(fixture);
    expect(detailTitle(el)).toBe(items[0].title);
    document.dispatchEvent(key('ArrowLeft'));
    await update(fixture);
    expect(detailTitle(el)).toBe(items[items.length - 1].title);
    document.dispatchEvent(key('ArrowRight'));
    await update(fixture);
    expect(detailTitle(el)).toBe(items[0].title);
    document.dispatchEvent(key('Escape'));
    await update(fixture);
    expect(el.querySelector(sel('edition.detail'))).toBeNull();
    expect(document.activeElement).toBe(opener);
  });

  it('steps only through the filtered items', async () => {
    const { fixture, el } = await create('business');
    chip(el, 'Riesgo').click();
    await update(fixture);
    all(el, 'edition.open-detail')[0].click();
    await update(fixture);
    const title = detailTitle(el);
    document.dispatchEvent(key('ArrowRight'));
    await update(fixture);
    expect(detailTitle(el)).toBe(title);
  });

  it('shows the executive brief and the priority map only in the business edition', async () => {
    const business = await create('business');
    expect(business.el.querySelectorAll(sel('edition.brief') + ' li').length).toBe(BUSINESS_EDITION.copy.brief!.length);
    expect(business.el.querySelector(sel('edition.priority-map'))).not.toBeNull();
    TestBed.resetTestingModule();
    const tech = await create('tech');
    expect(tech.el.querySelector(sel('edition.brief'))).toBeNull();
    expect(tech.el.querySelector(sel('edition.priority-map'))).toBeNull();
  });

  it('opens the detail from the priority map and returns focus to the dot', async () => {
    const { fixture, el } = await create('business');
    const dot = all(el, 'edition.priority-item')[0];
    dot.click();
    await update(fixture);
    expect(detailTitle(el)).toBe(dot.getAttribute('aria-label')!);
    document.dispatchEvent(key('Escape'));
    await update(fixture);
    expect(el.querySelector(sel('edition.detail'))).toBeNull();
    expect(document.activeElement).toBe(dot);
  });

  it('lists notes for tech and excluded items for business in the backstage', async () => {
    const tech = await create('tech');
    expect(tech.el.querySelectorAll('.backstage__item').length).toBe(TECH_EDITION.copy.notes.length);
    TestBed.resetTestingModule();
    const business = await create('business');
    expect(business.el.querySelectorAll('.backstage__item').length).toBe(BUSINESS_EDITION.excluded.length);
  });
});
