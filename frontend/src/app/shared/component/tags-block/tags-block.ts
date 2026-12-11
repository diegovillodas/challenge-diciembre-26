import { ChangeDetectionStrategy, Component, input } from '@angular/core';
import { ITagsBlock } from '../../model/block.model';
import { BlockFrame } from '../block-frame/block-frame';

/** Labelled groups of tags (positive or negative), inside the common block frame. */
@Component({
  selector: 'app-tags-block',
  imports: [BlockFrame],
  templateUrl: './tags-block.html',
  styleUrl: './tags-block.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class TagsBlock {
  readonly block = input.required<ITagsBlock>();
}
