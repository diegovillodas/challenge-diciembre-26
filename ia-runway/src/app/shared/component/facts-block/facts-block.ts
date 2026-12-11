import { ChangeDetectionStrategy, Component, input } from '@angular/core';
import { IFactsBlock } from '../../model/block.model';
import { BlockFrame } from '../block-frame/block-frame';

/** Label/value pairs with an optional note, inside the common block frame. */
@Component({
  selector: 'app-facts-block',
  imports: [BlockFrame],
  templateUrl: './facts-block.html',
  styleUrl: './facts-block.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class FactsBlock {
  readonly block = input.required<IFactsBlock>();
}
