import { ChangeDetectionStrategy, Component, DOCUMENT, inject } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { APP_NAME } from '../../../core/page-title.strategy';
import { Toolbar } from '../toolbar/toolbar';

const MAIN_CONTENT_ID = 'main-content';
const FOOTER_TAGLINE = `Bolet\u00edn semanal de IA para una firma de moda`;
const FOOTER_UPDATED = `Fuentes enlazadas en cada ficha \u00b7 Actualizado el 10 dic 2026`;

/** Main page frame: skip link, header with toolbar, main content and footer. */
@Component({
  selector: 'app-main-layout',
  imports: [RouterOutlet, Toolbar],
  templateUrl: './main-layout.html',
  styleUrl: './main-layout.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class MainLayout {
  private readonly document = inject(DOCUMENT);

  protected readonly mainId = MAIN_CONTENT_ID;
  protected readonly appName = APP_NAME;
  protected readonly tagline = FOOTER_TAGLINE;
  protected readonly updated = FOOTER_UPDATED;

  protected skipToContent(): void {
    this.document.getElementById(MAIN_CONTENT_ID)?.focus();
  }
}
