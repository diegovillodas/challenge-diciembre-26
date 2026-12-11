import { EnvironmentProviders, makeEnvironmentProviders } from '@angular/core';
import { SITE_NOTICE } from '../../shared/site-notice';
import { BUSINESS_EDITION } from './business-edition.data';
import { TECH_EDITION } from './tech-edition.data';

const WEEK_LABEL = `Semana del 4 al 10 dic 2026`;
const UPDATED_LABEL = `Actualizado el 10 dic 2026`;

/** Builds the static masthead notice from the edition data, so counts never go stale. */
export function buildEditionNotice(): readonly string[] {
  return [
    WEEK_LABEL,
    `${TECH_EDITION.items.length} novedades \u00b7 ${BUSINESS_EDITION.items.length} para negocio`,
    UPDATED_LABEL,
  ];
}

/** Provides SITE_NOTICE with the edition notice. Register once, in app.config.ts. */
export function provideEditionNotice(): EnvironmentProviders {
  return makeEnvironmentProviders([{ provide: SITE_NOTICE, useValue: buildEditionNotice() }]);
}
