import { Injectable } from '@angular/core';
import { EditionKey, IEdition } from '../model/edition.model';
import { BUSINESS_EDITION } from './business-edition.data';
import { TECH_EDITION } from './tech-edition.data';

const EDITIONS: Readonly<Record<EditionKey, IEdition>> = {
  tech: TECH_EDITION,
  business: BUSINESS_EDITION,
};

/** Provides the weekly editions. Provided at feature route level, not in root. */
@Injectable()
export class EditionService {
  getEdition(key: EditionKey): IEdition {
    return EDITIONS[key];
  }

  isEditionKey(value: unknown): value is EditionKey {
    return value === 'tech' || value === 'business';
  }
}
