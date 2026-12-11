/**
 * Generic content blocks of a detail sheet, defined by their shape, not by their meaning.
 * The block title carries the meaning (Ficha t\u00e9cnica, Precios, Valoraci\u00f3n...).
 */
export type BlockKind = 'facts' | 'list' | 'tags' | 'scale';

export interface IFact {
  readonly label: string;
  readonly value: string;
}

/** Label/value pairs: specs, prices, availability. */
export interface IFactsBlock {
  readonly kind: 'facts';
  readonly title: string;
  readonly items: readonly IFact[];
  readonly note?: string;
}

/** Plain texts: numbered steps (ordered) or bullet points. */
export interface IListBlock {
  readonly kind: 'list';
  readonly title: string;
  readonly ordered: boolean;
  readonly items: readonly string[];
}

export type TagState = 'positive' | 'negative';

/** A labelled group of tags; the label states its meaning so colour is never the only cue. */
export interface ITagGroup {
  readonly label: string;
  readonly state: TagState;
  readonly tags: readonly string[];
}

/** Groups of tags: who signs and who does not, supported or not. */
export interface ITagsBlock {
  readonly kind: 'tags';
  readonly title: string;
  readonly groups: readonly ITagGroup[];
}

/** Three-step level; the visible text (levelLabel) always accompanies the graphic. */
export type ScaleLevel = 1 | 2 | 3;

export interface IScaleItem {
  readonly label: string;
  readonly level: ScaleLevel;
  readonly levelLabel: string;
}

/** Rated dimensions (impact, effort, urgency...) with an optional note. */
export interface IScaleBlock {
  readonly kind: 'scale';
  readonly title: string;
  readonly items: readonly IScaleItem[];
  readonly note?: string;
}

export type IBlock = IFactsBlock | IListBlock | ITagsBlock | IScaleBlock;
