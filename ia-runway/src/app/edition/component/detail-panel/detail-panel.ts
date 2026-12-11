import {
  afterNextRender,
  ChangeDetectionStrategy,
  Component,
  computed,
  ElementRef,
  inject,
  input,
  output,
  viewChild,
} from '@angular/core';
import { BlockRenderer } from '../../../shared/component/block-renderer/block-renderer';
import { Swatch } from '../../../shared/component/swatch/swatch';
import { INewsItem } from '../../model/edition.model';

const FOCUSABLE_SELECTOR = 'a[href], button:not([disabled])';
const KEY_TAB = 'Tab';
const KEY_ESCAPE = 'Escape';
const KEY_NEXT = 'ArrowRight';
const KEY_PREVIOUS = 'ArrowLeft';

/**
 * Side panel with the full news item, like the quick view of a product page.
 * Owns its keyboard behaviour (Esc, arrows, focus trap) and only emits events.
 */
@Component({
  selector: 'app-detail-panel',
  imports: [Swatch, BlockRenderer],
  templateUrl: './detail-panel.html',
  styleUrl: './detail-panel.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
  host: {
    '[style.--tone]': 'toneVar()',
    '(keydown)': 'trapFocus($event)',
    '(document:keydown)': 'onShortcut($event)',
  },
})
export class DetailPanel {
  private readonly host = inject<ElementRef<HTMLElement>>(ElementRef);
  private readonly closeButton = viewChild.required<ElementRef<HTMLButtonElement>>('closeButton');

  readonly item = input.required<INewsItem>();
  readonly whyLabel = input.required<string>();
  readonly closed = output<void>();
  readonly stepped = output<1 | -1>();

  protected readonly toneVar = computed(() => `var(--tone-${this.item().tone})`);

  constructor() {
    afterNextRender(() => this.closeButton().nativeElement.focus());
  }

  protected onShortcut(event: KeyboardEvent): void {
    if (event.key === KEY_ESCAPE) {
      this.closed.emit();
    } else if (event.key === KEY_NEXT) {
      this.stepped.emit(1);
    } else if (event.key === KEY_PREVIOUS) {
      this.stepped.emit(-1);
    }
  }

  protected trapFocus(event: KeyboardEvent): void {
    if (event.key !== KEY_TAB) {
      return;
    }
    const focusable = Array.from(
      this.host.nativeElement.querySelectorAll<HTMLElement>(FOCUSABLE_SELECTOR),
    );
    if (focusable.length === 0) {
      return;
    }
    const first = focusable[0];
    const last = focusable[focusable.length - 1];
    const active = document.activeElement;
    if (event.shiftKey && active === first) {
      event.preventDefault();
      last.focus();
    } else if (!event.shiftKey && active === last) {
      event.preventDefault();
      first.focus();
    }
  }
}
