import { ChangeDetectionStrategy, Component, computed, input } from '@angular/core';

export type SwatchVariant = 'card' | 'panel';

const PANEL: SwatchVariant = 'panel';

/**
 * Decorative fabric swatch with the look number. Single source of the tone gradient,
 * shared by the look card and the detail panel. The tone is a token name (sand, sage...).
 */
@Component({
  selector: 'app-swatch',
  templateUrl: './swatch.html',
  styleUrl: './swatch.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
  host: {
    'aria-hidden': 'true',
    '[style.--tone]': 'toneVar()',
    '[class.swatch--card]': '!isPanel()',
    '[class.swatch--panel]': 'isPanel()',
  },
})
export class Swatch {
  readonly tone = input.required<string>();
  readonly number = input.required<string>();
  readonly caption = input('');
  readonly variant = input<SwatchVariant>('card');

  protected readonly toneVar = computed(() => `var(--tone-${this.tone()})`);
  protected readonly isPanel = computed(() => this.variant() === PANEL);
}
