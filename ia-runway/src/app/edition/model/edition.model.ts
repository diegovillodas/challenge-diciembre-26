import { IBlock } from '../../shared/model/block.model';

/** Edition shown to each audience: tech team (part A) or business profiles (part B). */
export type EditionKey = 'tech' | 'business';

/** Colour token names; each maps to a --tone-* custom property in styles.scss. */
export type ToneToken = 'sand' | 'sage' | 'lilac' | 'oxblood' | 'ecru' | 'graphite';

/** Editorial assessment (not source data): business impact and when to act. */
export type PriorityImpact = 'high' | 'medium';
export type PriorityHorizon = 'now' | 'mid' | 'later';

export interface IPriority {
  readonly impact: PriorityImpact;
  readonly horizon: PriorityHorizon;
}

export interface INewsItem {
  readonly id: string;
  readonly number: string;
  readonly date: string;
  readonly house: string;
  readonly tag: string;
  readonly tone: ToneToken;
  readonly title: string;
  readonly summary: string;
  readonly why?: string;
  /** Optional position in the priority map; items without it are not plotted. */
  readonly priority?: IPriority;
  /** Detail sheet modules, rendered generically through the block registry. */
  readonly blocks: readonly IBlock[];
  readonly url: string;
  readonly source: string;
}

export interface IExcludedItem {
  readonly title: string;
  readonly reason: string;
}

export interface IEditionCopy {
  readonly part: string;
  readonly kicker: string;
  readonly title: string;
  readonly emphasis: string;
  readonly lede: string;
  /** Optional executive summary (En 30 segundos); hidden when absent. */
  readonly brief?: readonly string[];
  readonly whyLabel: string;
  readonly backstageTitle: string;
  readonly notes: readonly string[];
}

export interface IEdition {
  readonly key: EditionKey;
  readonly copy: IEditionCopy;
  readonly items: readonly INewsItem[];
  readonly excluded: readonly IExcludedItem[];
}
