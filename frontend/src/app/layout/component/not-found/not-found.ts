import { ChangeDetectionStrategy, Component } from '@angular/core';
import { RouterLink } from '@angular/router';

const HOME_PATH = '/tecnologia';
const NOT_FOUND_TITLE = `Este look no est\u00e1 en la colecci\u00f3n`;
const NOT_FOUND_TEXT = `La p\u00e1gina que buscas no existe o ha cambiado de direcci\u00f3n.`;
const HOME_LABEL = `Volver a la edici\u00f3n Tecnolog\u00eda`;

/** 404 page for unknown routes. */
@Component({
  selector: 'app-not-found',
  imports: [RouterLink],
  templateUrl: './not-found.html',
  styleUrl: './not-found.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class NotFound {
  protected readonly homePath = HOME_PATH;
  protected readonly heading = NOT_FOUND_TITLE;
  protected readonly text = NOT_FOUND_TEXT;
  protected readonly homeLabel = HOME_LABEL;
}
