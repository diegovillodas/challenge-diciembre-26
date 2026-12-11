import { ChangeDetectionStrategy, Component, computed, input, output } from '@angular/core';
import { INewsItem } from '../../model/edition.model';
import { Swatch } from '../../../shared/component/swatch/swatch';

const STAGGER_MS = 80;

/** One news item shown as a numbered look, like a runway or catalogue card. */
@Component({
  selector: 'app-look-card',
  imports: [Swatch],
  templateUrl: './look-card.html',
  styleUrl: './look-card.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
  host: {
    '[style.--tone]': 'toneVar()',
    '[style.animation-delay.ms]': 'delayMs()',
  },
})
export class LookCard {
  readonly item = input.required<INewsItem>();
  readonly whyLabel = input.required<string>();
  readonly index = input(0);
  readonly row = input(false);
  readonly opened = output<HTMLElement>();

  protected readonly toneVar = computed(() => `var(--tone-${this.item().tone})`);
  protected readonly delayMs = computed(() => this.index() * STAGGER_MS);
}
