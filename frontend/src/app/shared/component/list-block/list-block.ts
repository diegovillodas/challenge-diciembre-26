import { ChangeDetectionStrategy, Component, input } from '@angular/core';
import { IListBlock } from '../../model/block.model';
import { BlockFrame } from '../block-frame/block-frame';

/** Numbered steps or bullet points, inside the common block frame. */
@Component({
  selector: 'app-list-block',
  imports: [BlockFrame],
  templateUrl: './list-block.html',
  styleUrl: './list-block.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ListBlock {
  readonly block = input.required<IListBlock>();
}
