import { ChangeDetectionStrategy, Component, computed, input, output } from '@angular/core';
import { INewsItem, PriorityHorizon, PriorityImpact } from '../../model/edition.model';

interface IAxis<T> {
  readonly key: T;
  readonly label: string;
}

export interface IMapOpen {
  readonly id: string;
  readonly trigger: HTMLElement;
}

const IMPACTS: readonly IAxis<PriorityImpact>[] = [
  { key: 'high', label: `Impacto alto` },
  { key: 'medium', label: `Impacto medio` },
];

const HORIZONS: readonly IAxis<PriorityHorizon>[] = [
  { key: 'now', label: `Actuar ya` },
  { key: 'mid', label: `3\u20136 meses` },
  { key: 'later', label: `2027 o despu\u00e9s` },
];

/**
 * Impact x horizon matrix of the items that carry an editorial priority.
 * Rendered as a real table so row and column headers give each cell its meaning.
 */
@Component({
  selector: 'app-priority-map',
  templateUrl: './priority-map.html',
  styleUrl: './priority-map.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class PriorityMap {
  readonly items = input.required<readonly INewsItem[]>();
  readonly opened = output<IMapOpen>();

  protected readonly horizons = HORIZONS;

  protected readonly plotted = computed(() => this.items().filter((item) => item.priority));

  protected readonly rows = computed(() =>
    IMPACTS.map((impact) => ({
      ...impact,
      cells: HORIZONS.map((horizon) => ({
        ...horizon,
        items: this.plotted().filter(
          (item) => item.priority?.impact === impact.key && item.priority?.horizon === horizon.key,
        ),
      })),
    })),
  );

  protected toneVar(item: INewsItem): string {
    return `var(--tone-${item.tone})`;
  }
}
