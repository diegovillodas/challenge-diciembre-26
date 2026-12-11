import { inject, Injectable } from '@angular/core';
import { Title } from '@angular/platform-browser';
import { RouterStateSnapshot, TitleStrategy } from '@angular/router';

export const APP_NAME = 'IA Runway';
const TITLE_SEPARATOR = ' \u00b7 ';

/** Builds document titles as {Page} \u00b7 IA Runway from each route title. */
@Injectable()
export class PageTitleStrategy extends TitleStrategy {
  private readonly title = inject(Title);

  override updateTitle(snapshot: RouterStateSnapshot): void {
    const pageTitle = this.buildTitle(snapshot);
    this.title.setTitle(pageTitle ? `${pageTitle}${TITLE_SEPARATOR}${APP_NAME}` : APP_NAME);
  }
}
