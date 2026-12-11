import { TestBed } from '@angular/core/testing';
import { INewsItem } from '../../model/edition.model';
import { BUSINESS_EDITION } from '../../service/business-edition.data';
import { TECH_EDITION } from '../../service/tech-edition.data';
import { IMapOpen, PriorityMap } from './priority-map';

const sel = (id: string): string => `[data-testid=${JSON.stringify(id)}]`;

function render(items: readonly INewsItem[]): { el: HTMLElement; events: IMapOpen[] } {
  TestBed.configureTestingModule({ imports: [PriorityMap] });
  const fixture = TestBed.createComponent(PriorityMap);
  const events: IMapOpen[] = [];
  fixture.componentInstance.opened.subscribe((e) => events.push(e));
  fixture.componentRef.setInput('items', items);
  fixture.detectChanges();
  return { el: fixture.nativeElement as HTMLElement, events };
}

const cell = (el: HTMLElement, row: number, col: number): HTMLElement =>
  el.querySelectorAll('tbody tr')[row].querySelectorAll('td')[col] as HTMLElement;

describe('PriorityMap', () => {
  it('renders nothing when no item has a priority', () => {
    const { el } = render(TECH_EDITION.items);
    expect(el.querySelector(sel('edition.priority-map'))).toBeNull();
  });

  it('renders a table with column and row headers and one button per item', () => {
    const { el } = render(BUSINESS_EDITION.items);
    expect(el.querySelectorAll('th[scope=col]').length).toBe(3);
    expect(el.querySelectorAll('th[scope=row]').length).toBe(2);
    expect(el.querySelectorAll(sel('edition.priority-item')).length).toBe(BUSINESS_EDITION.items.length);
  });

  it('places each item in its impact and horizon cell', () => {
    const { el } = render(BUSINESS_EDITION.items);
    const nano = BUSINESS_EDITION.items.find((i) => i.id === 'nano-banana-3')!;
    const glasses = BUSINESS_EDITION.items.find((i) => i.id === 'android-xr-eyewear')!;
    expect(cell(el, 0, 0).querySelector('button')?.getAttribute('aria-label')).toBe(nano.title);
    expect(cell(el, 1, 2).querySelector('button')?.getAttribute('aria-label')).toBe(glasses.title);
    expect(cell(el, 1, 1).querySelector('button')).toBeNull();
  });

  it('emits the item id and its own button when a dot is pressed', () => {
    const { el, events } = render(BUSINESS_EDITION.items);
    const button = el.querySelectorAll<HTMLElement>(sel('edition.priority-item'))[0];
    button.click();
    expect(events.length).toBe(1);
    expect(events[0].trigger).toBe(button);
    expect(BUSINESS_EDITION.items.some((i) => i.id === events[0].id)).toBeTrue();
  });
});
