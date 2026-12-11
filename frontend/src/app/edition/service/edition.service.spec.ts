import { TestBed } from '@angular/core/testing';
import { BUSINESS_EDITION } from './business-edition.data';
import { EditionService } from './edition.service';
import { TECH_EDITION } from './tech-edition.data';

describe('EditionService', () => {
  let service: EditionService;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [EditionService] });
    service = TestBed.inject(EditionService);
  });

  it('returns the tech edition for the tech key', () => {
    expect(service.getEdition('tech')).toBe(TECH_EDITION);
  });

  it('returns the business edition for the business key', () => {
    expect(service.getEdition('business')).toBe(BUSINESS_EDITION);
  });

  it('accepts the known edition keys', () => {
    expect(service.isEditionKey('tech')).toBeTrue();
    expect(service.isEditionKey('business')).toBeTrue();
  });

  it('rejects unknown or non-string values', () => {
    for (const value of ['negocio', 'TECH', '', undefined, null, 1, {}]) {
      expect(service.isEditionKey(value)).withContext(String(value)).toBeFalse();
    }
  });
});
