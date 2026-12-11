import { InjectionToken } from '@angular/core';

/**
 * Short static notice items shown in the masthead bar (edition, count, last update).
 * Wired at the app root so the layout does not depend on any feature. Empty by default.
 */
export const SITE_NOTICE = new InjectionToken<readonly string[]>(`SITE_NOTICE`, {
  providedIn: 'root',
  factory: () => [],
});
