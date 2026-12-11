import { ChangeDetectionStrategy, Component, input } from '@angular/core';
import { IScaleBlock, ScaleLevel } from '../../model/block.model';
import { BlockFrame } from '../block-frame/block-frame';

const STEPS: readonly ScaleLevel[] = [1, 2, 3];

/** Rated dimensions on a three-step scale with visible text, inside the common block frame. */
@Component({
  selector: 'app-scale-block',
  imports: [BlockFrame],
  templateUrl: './scale-block.html',
  styleUrl: './scale-block.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ScaleBlock {
  readonly block = input.required<IScaleBlock>();
  protected readonly steps = STEPS;
}
