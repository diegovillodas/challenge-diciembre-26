import { ChangeDetectionStrategy, Component, computed, inject, signal } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { EditionKey, INewsItem } from '../../model/edition.model';
import { EditionService } from '../../service/edition.service';
import { DetailPanel } from '../detail-panel/detail-panel';
import { LookCard } from '../look-card/look-card';
import { PriorityMap } from '../priority-map/priority-map';

export type Density = 1 | 2 | 3;

const ALL_TAGS = `Todas`;
const DEFAULT_KEY: EditionKey = 'tech';
const DEFAULT_DENSITY: Density = 2;
const DENSITIES: readonly Density[] = [1, 2, 3];
const ROUTE_DATA_KEY = 'edition';

/**
 * Weekly edition page. Owns the page state only (filter, density, open item);
 * cards and the detail panel handle their own presentation and keyboard.
 */
@Component({
  selector: 'app-edition-page',
  imports: [DetailPanel, LookCard, PriorityMap],
  templateUrl: './edition-page.html',
  styleUrl: './edition-page.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class EditionPage {
  private readonly route = inject(ActivatedRoute);
  private readonly editionService = inject(EditionService);
  private returnFocusTo: HTMLElement | null = null;

  private readonly key: EditionKey = this.resolveKey(this.route.snapshot.data[ROUTE_DATA_KEY]);
  protected readonly edition = this.editionService.getEdition(this.key);
  protected readonly tags: readonly string[] = [ALL_TAGS, ...new Set(this.edition.items.map((item) => item.tag))];
  protected readonly densities = DENSITIES;

  protected readonly filter = signal(ALL_TAGS);
  protected readonly density = signal<Density>(DEFAULT_DENSITY);
  protected readonly openId = signal<string | null>(null);

  protected readonly visible = computed<readonly INewsItem[]>(() =>
    this.filter() === ALL_TAGS
      ? this.edition.items
      : this.edition.items.filter((item) => item.tag === this.filter()),
  );
  protected readonly current = computed(
    () => this.edition.items.find((item) => item.id === this.openId()) ?? null,
  );

  protected open(id: string, trigger: HTMLElement): void {
    this.returnFocusTo = trigger;
    this.openId.set(id);
  }

  protected close(): void {
    this.openId.set(null);
    this.returnFocusTo?.focus();
    this.returnFocusTo = null;
  }

  protected step(direction: 1 | -1): void {
    const list = this.visible();
    const index = list.findIndex((item) => item.id === this.openId());
    if (index < 0) {
      return;
    }
    this.openId.set(list[(index + direction + list.length) % list.length].id);
  }

  private resolveKey(value: unknown): EditionKey {
    return this.editionService.isEditionKey(value) ? value : DEFAULT_KEY;
  }
}
