import { ChangeDetectionStrategy, Component, input } from '@angular/core';

const ID_PREFIX = 'block-title-';
let nextId = 0;

/** Common frame for every content block: same title, divider, spacing and typography. */
@Component({
  selector: 'app-block-frame',
  templateUrl: './block-frame.html',
  styleUrl: './block-frame.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class BlockFrame {
  readonly heading = input.required<string>();
  protected readonly titleId = `${ID_PREFIX}${nextId++}`;
}
