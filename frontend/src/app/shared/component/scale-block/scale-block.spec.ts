import { TestBed } from '@angular/core/testing';
import { IScaleBlock } from '../../model/block.model';
import { ScaleBlock } from './scale-block';

const BLOCK: IScaleBlock = {
  kind: 'scale',
  title: 'Valoraci\u00f3n',
  items: [
    { label: 'Impacto', level: 3, levelLabel: 'Alto' },
    { label: 'Esfuerzo', level: 1, levelLabel: 'Bajo' },
  ],
  note: 'Responsable: Marketing',
};

function render(block: IScaleBlock): HTMLElement {
  TestBed.configureTestingModule({ imports: [ScaleBlock] });
  const fixture = TestBed.createComponent(ScaleBlock);
  fixture.componentRef.setInput('block', block);
  fixture.detectChanges();
  return fixture.nativeElement as HTMLElement;
}

describe('ScaleBlock', () => {
  it('renders the common frame with its title', () => {
    const el = render(BLOCK);
    expect(el.querySelector('section.block-frame h3')?.textContent?.trim()).toBe('Valoraci\u00f3n');
  });

  it('renders one row per dimension with its visible level text', () => {
    const el = render(BLOCK);
    const rows = el.querySelectorAll('.scale__row');
    expect(rows.length).toBe(2);
    expect(rows[0].querySelector('dt')?.textContent?.trim()).toBe('Impacto');
    expect(rows[0].querySelector('.scale__text')?.textContent?.trim()).toBe('Alto');
  });

  it('fills as many steps as the level and hides the meter from assistive technology', () => {
    const el = render(BLOCK);
    const rows = el.querySelectorAll('.scale__row');
    expect(rows[0].querySelectorAll('.scale__step--on').length).toBe(3);
    expect(rows[1].querySelectorAll('.scale__step--on').length).toBe(1);
    expect(rows[1].querySelectorAll('.scale__step').length).toBe(3);
    expect(rows[0].querySelector('.scale__meter')?.getAttribute('aria-hidden')).toBe('true');
  });

  it('shows the note only when present', () => {
    expect(render(BLOCK).querySelector('.scale__note')?.textContent?.trim()).toBe('Responsable: Marketing');
    TestBed.resetTestingModule();
    expect(render({ ...BLOCK, note: undefined }).querySelector('.scale__note')).toBeNull();
  });
});
