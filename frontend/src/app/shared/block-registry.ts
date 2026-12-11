import { InjectionToken, Type } from '@angular/core';
import { FactsBlock } from './component/facts-block/facts-block';
import { ListBlock } from './component/list-block/list-block';
import { TagsBlock } from './component/tags-block/tags-block';
import { ScaleBlock } from './component/scale-block/scale-block';
import { BlockKind } from './model/block.model';

/** Maps every block kind to the component that renders it. A missing kind fails at compile time. */
export type BlockRegistry = Readonly<Record<BlockKind, Type<unknown>>>;

const DEFAULT_BLOCK_REGISTRY: BlockRegistry = {
  facts: FactsBlock,
  list: ListBlock,
  tags: TagsBlock,
  scale: ScaleBlock,
};

/**
 * Block kind to component registry. Provided in root with the default map;
 * override it to add or replace block components without touching the renderer.
 */
export const BLOCK_REGISTRY = new InjectionToken<BlockRegistry>(`BLOCK_REGISTRY`, {
  providedIn: 'root',
  factory: () => DEFAULT_BLOCK_REGISTRY,
});
