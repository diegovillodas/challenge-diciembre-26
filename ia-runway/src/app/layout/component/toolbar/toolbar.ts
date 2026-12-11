import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { APP_NAME } from '../../../core/page-title.strategy';
import { SITE_NOTICE } from '../../../shared/site-notice';

export interface INavLink {
  readonly path: string;
  readonly label: string;
}

const NAV_LINKS: readonly INavLink[] = [
  { path: '/tecnologia', label: `Tecnolog\u00eda` },
  { path: '/negocio', label: `Negocio` },
];

/**
 * Fashion-style masthead: edition tabs, centred logo and a static notice bar.
 * The notice comes from the SITE_NOTICE token, so the layout does not depend on any feature.
 */
@Component({
  selector: 'app-toolbar',
  imports: [RouterLink, RouterLinkActive],
  templateUrl: './toolbar.html',
  styleUrl: './toolbar.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Toolbar {
  protected readonly appName = APP_NAME;
  protected readonly links = NAV_LINKS;
  protected readonly notice = inject(SITE_NOTICE);
}
