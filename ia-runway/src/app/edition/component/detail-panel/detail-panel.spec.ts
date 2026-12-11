import { ComponentFixture, TestBed } from '@angular/core/testing';
import { INewsItem } from '../../model/edition.model';
import { BUSINESS_EDITION } from '../../service/business-edition.data';
import { TECH_EDITION } from '../../service/tech-edition.data';
import { DetailPanel } from './detail-panel';

const byTestId = (el: HTMLElement, id: string): HTMLElement => el.querySelector(`[data-testid=${JSON.stringify(id)}]`) as HTMLElement;
const key = (k: string, shiftKey = false): KeyboardEvent => new KeyboardEvent('keydown', { key: k, shiftKey, bubbles: true, cancelable: true });

describe('DetailPanel', () => {
  let fixture: ComponentFixture<DetailPanel>;
  let el: HTMLElement;
  let closed: number;
  let steps: number[];

  async function create(item: INewsItem): Promise<void> {
    fixture = TestBed.createComponent(DetailPanel);
    fixture.componentRef.setInput('item', item);
    fixture.componentRef.setInput('whyLabel', 'Por qu\u00e9');
    closed = 0;
    steps = [];
    fixture.componentInstance.closed.subscribe(() => closed++);
    fixture.componentInstance.stepped.subscribe((d) => steps.push(d));
    fixture.detectChanges();
    await fixture.whenStable();
    el = fixture.nativeElement as HTMLElement;
  }

  beforeEach(() => TestBed.configureTestingModule({ imports: [DetailPanel] }));

  it('renders title, swatch and one block per item block, without why when absent', async () => {
    const item = TECH_EDITION.items[0];
    await create(item);
    expect(el.querySelector('h2')?.textContent?.trim()).toBe(item.title);
    expect(el.querySelector('app-swatch')).not.toBeNull();
    expect(el.querySelectorAll('section.block-frame').length).toBe(item.blocks.length);
    expect(el.querySelector('.detail__why')).toBeNull();
  });

  it('renders the why block when present', async () => {
    await create(BUSINESS_EDITION.items[0]);
    expect(el.querySelector('.detail__why')?.textContent).toContain('Por qu\u00e9');
  });

  it('moves focus to the close button when opened', async () => {
    await create(TECH_EDITION.items[0]);
    expect(document.activeElement).toBe(byTestId(el, 'edition.detail-close'));
  });

  it('emits closed on Escape and steps on arrow keys', async () => {
    await create(TECH_EDITION.items[0]);
    document.dispatchEvent(key('Escape'));
    document.dispatchEvent(key('ArrowRight'));
    document.dispatchEvent(key('ArrowLeft'));
    document.dispatchEvent(key('a'));
    expect(closed).toBe(1);
    expect(steps).toEqual([1, -1]);
  });

  it('emits from the close button, the veil and the navigation buttons', async () => {
    await create(TECH_EDITION.items[0]);
    byTestId(el, 'edition.detail-close').click();
    (el.querySelector('.detail__veil') as HTMLElement).click();
    byTestId(el, 'edition.detail-next').click();
    byTestId(el, 'edition.detail-prev').click();
    expect(closed).toBe(2);
    expect(steps).toEqual([1, -1]);
  });

  it('keeps Tab focus inside the panel', async () => {
    await create(TECH_EDITION.items[0]);
    const first = byTestId(el, 'edition.detail-close');
    const last = byTestId(el, 'edition.detail-next');
    last.focus();
    const forward = key('Tab');
    last.dispatchEvent(forward);
    expect(forward.defaultPrevented).toBeTrue();
    expect(document.activeElement).toBe(first);
    const backward = key('Tab', true);
    first.dispatchEvent(backward);
    expect(backward.defaultPrevented).toBeTrue();
    expect(document.activeElement).toBe(last);
  });

  it('lets Tab move normally between middle elements', async () => {
    await create(TECH_EDITION.items[0]);
    const source = byTestId(el, 'edition.detail-source');
    source.focus();
    const event = key('Tab');
    source.dispatchEvent(event);
    expect(event.defaultPrevented).toBeFalse();
  });
});
