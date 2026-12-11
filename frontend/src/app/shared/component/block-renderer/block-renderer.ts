import { NgComponentOutlet } from '@angular/common';
import { ChangeDetectionStrategy, Component, computed, inject, input, Type } from '@angular/core';
import { BLOCK_REGISTRY } from '../../block-registry';
import { IBlock } from '../../model/block.model';

export interface IRenderedBlock {
  readonly component: Type<unknown>;
  readonly inputs: Readonly<Record<string, unknown>>;
}

/** Renders a list of blocks by looking up each kind in the block registry. */
@Component({
  selector: 'app-block-renderer',
  imports: [NgComponentOutlet],
  templateUrl: './block-renderer.html',
  styleUrl: './block-renderer.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class BlockRenderer {
  private readonly registry = inject(BLOCK_REGISTRY);

  readonly blocks = input.required<readonly IBlock[]>();

  protected readonly rendered = computed<readonly IRenderedBlock[]>(() =>
    this.blocks().map((block) => ({ component: this.registry[block.kind], inputs: { block } })),
  );
}
