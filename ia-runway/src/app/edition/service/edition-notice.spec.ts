import { TestBed } from '@angular/core/testing';
import { SITE_NOTICE } from '../../shared/site-notice';
import { BUSINESS_EDITION } from './business-edition.data';
import { buildEditionNotice, provideEditionNotice } from './edition-notice';
import { TECH_EDITION } from './tech-edition.data';

describe('Edition notice', () => {
  it('builds week, counts and update texts from the edition data', () => {
    const notice = buildEditionNotice();
    expect(notice.length).toBe(3);
    expect(notice[1]).toContain(String(TECH_EDITION.items.length));
    expect(notice[1]).toContain(String(BUSINESS_EDITION.items.length));
    expect(notice.every((text) => text.length > 0)).toBeTrue();
  });

  it('provides the notice through SITE_NOTICE', () => {
    TestBed.configureTestingModule({ providers: [provideEditionNotice()] });
    expect(TestBed.inject(SITE_NOTICE)).toEqual(buildEditionNotice());
  });

  it('defaults SITE_NOTICE to an empty list when not provided', () => {
    TestBed.configureTestingModule({});
    expect(TestBed.inject(SITE_NOTICE)).toEqual([]);
  });
});
