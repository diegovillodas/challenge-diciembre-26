import { EnvironmentProviders, makeEnvironmentProviders } from '@angular/core';
import { TitleStrategy } from '@angular/router';
import { PageTitleStrategy } from './page-title.strategy';

/**
 * Global singleton providers. Register only once, in app.config.ts.
 */
export function provideCore(): EnvironmentProviders {
  return makeEnvironmentProviders([
    { provide: TitleStrategy, useClass: PageTitleStrategy },
  ]);
}
