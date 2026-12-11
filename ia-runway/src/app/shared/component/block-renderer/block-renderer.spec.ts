import { ChangeDetectionStrategy, Component, input } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { BLOCK_REGISTRY, BlockRegistry } from '../../block-registry';
import { IBlock } from '../../model/block.model';
import { BlockRenderer } from './block-renderer';

const FACTS: IBlock = { kind: 'facts', title: 'Ficha', items: [{ label: 'Modelo', value: 'X1' }, { label: 'Precio', value: '10 $' }], note: 'Nota final' };
const ORDERED: IBlock = { kind: 'list', title: 'Pasos', ordered: true, items: ['Uno', 'Dos'] };
const BULLETS: IBlock = { kind: 'list', title: 'Equipos', ordered: false, items: ['Marketing'] };
const TAGS: IBlock = { kind: 'tags', title: 'Firman', groups: [
  { label: 'Si', state: 'positive', tags: ['A', 'B'] },
  { label: 'No', state: 'negative', tags: ['C'] },
] };

@Component({
  selector: 'app-stub-block',
  template: '<p class=stub>{{ block().title }}</p>',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
class StubBlock {
  readonly block = input.required<IBlock>();
}

function render(blocks: readonly IBlock[]): { fixture: ComponentFixture<BlockRenderer>; el: HTMLElement } {
  const fixture = TestBed.createComponent(BlockRenderer);
  fixture.componentRef.setInput('blocks', blocks);
  fixture.detectChanges();
  return { fixture, el: fixture.nativeElement as HTMLElement };
}

describe('BlockRenderer', () => {
  describe('with the default registry', () => {
    beforeEach(() => TestBed.configureTestingModule({ imports: [BlockRenderer] }));

    it('renders one labelled frame per block with its title as h3', () => {
      const { el } = render([FACTS, ORDERED, TAGS]);
      const sections = el.querySelectorAll('section.block-frame');
      expect(sections.length).toBe(3);
      sections.forEach((section) => {
        const h3 = section.querySelector('h3')!;
        expect(section.getAttribute('aria-labelledby')).toBe(h3.id);
      });
      expect(Array.from(el.querySelectorAll('h3')).map((h) => h.textContent?.trim())).toEqual(['Ficha', 'Pasos', 'Firman']);
    });

    it('renders facts as a definition list with the note', () => {
      const { el } = render([FACTS]);
      expect(el.querySelectorAll('dl .facts__row').length).toBe(2);
      expect(el.querySelector('dt')?.textContent?.trim()).toBe('Modelo');
      expect(el.querySelector('dd')?.textContent?.trim()).toBe('X1');
      expect(el.querySelector('.facts__note')?.textContent?.trim()).toBe('Nota final');
    });

    it('renders ordered lists as ol and bullet lists as ul', () => {
      const { el } = render([ORDERED, BULLETS]);
      expect(el.querySelectorAll('ol li').length).toBe(2);
      expect(el.querySelectorAll('ul.list--bullets li').length).toBe(1);
    });

    it('renders tag groups with a visible label and their state', () => {
      const { el } = render([TAGS]);
      expect(Array.from(el.querySelectorAll('.tags__label')).map((l) => l.textContent?.trim())).toEqual(['Si', 'No']);
      expect(el.querySelectorAll('.tags__tag--positive').length).toBe(2);
      expect(el.querySelectorAll('.tags__tag--negative').length).toBe(1);
    });

    it('renders nothing for an empty list', () => {
      const { el } = render([]);
      expect(el.querySelectorAll('section').length).toBe(0);
    });
  });

  describe('with a custom registry', () => {
    it('uses the component registered for each kind', () => {
      const registry: BlockRegistry = { facts: StubBlock, list: StubBlock, tags: StubBlock, scale: StubBlock };
      TestBed.configureTestingModule({ imports: [BlockRenderer], providers: [{ provide: BLOCK_REGISTRY, useValue: registry }] });
      const { el } = render([FACTS, TAGS]);
      expect(Array.from(el.querySelectorAll('p.stub')).map((p) => p.textContent?.trim())).toEqual(['Ficha', 'Firman']);
      expect(el.querySelectorAll('section').length).toBe(0);
    });
  });
});
