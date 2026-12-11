import { IBlock } from '../../shared/model/block.model';
import { IEdition, ToneToken } from '../model/edition.model';
import { BUSINESS_EDITION } from './business-edition.data';
import { TECH_EDITION } from './tech-edition.data';

const TONES: readonly ToneToken[] = ['sand', 'sage', 'lilac', 'oxblood', 'ecru', 'graphite'];

function blockHasContent(block: IBlock): boolean {
  switch (block.kind) {
    case 'facts':
      return block.items.length > 0 && block.items.every((f) => f.label.length > 0 && f.value.length > 0);
    case 'list':
      return block.items.length > 0 && block.items.every((t) => t.length > 0);
    case 'tags':
      return block.groups.length > 0 && block.groups.every((g) => g.label.length > 0 && g.tags.length > 0);
    case 'scale':
      return block.items.length > 0 && block.items.every((s) => s.label.length > 0 && s.levelLabel.length > 0 && s.level >= 1 && s.level <= 3);
  }
}

function checkEdition(edition: IEdition): void {
  describe(`${edition.key} edition`, () => {
    it('has unique ids', () => {
      const ids = edition.items.map((i) => i.id);
      expect(new Set(ids).size).toBe(ids.length);
    });

    it('numbers the looks in order', () => {
      edition.items.forEach((item, index) => {
        expect(item.number).withContext(item.id).toBe(String(index + 1).padStart(2, '0'));
      });
    });

    it('gives every item text, an https source, a valid tone and at least one block', () => {
      for (const item of edition.items) {
        expect(item.title.length).withContext(item.id).toBeGreaterThan(0);
        expect(item.summary.length).withContext(item.id).toBeGreaterThan(0);
        expect(item.source.length).withContext(item.id).toBeGreaterThan(0);
        expect(item.url.startsWith('https://')).withContext(item.id).toBeTrue();
        expect(TONES).withContext(item.id).toContain(item.tone);
        expect(item.blocks.length).withContext(item.id).toBeGreaterThan(0);
      }
    });

    it('fills every block with a title and content', () => {
      for (const item of edition.items) {
        for (const block of item.blocks) {
          expect(block.title.length).withContext(item.id).toBeGreaterThan(0);
          expect(blockHasContent(block)).withContext(`${item.id} ${block.kind}`).toBeTrue();
        }
      }
    });
  });
}

describe('Edition data', () => {
  checkEdition(TECH_EDITION);
  checkEdition(BUSINESS_EDITION);

  it('explains why every business item matters', () => {
    for (const item of BUSINESS_EDITION.items) {
      expect(item.why?.length ?? 0).withContext(item.id).toBeGreaterThan(0);
    }
  });

  it('positions every business item in the priority map and rates it', () => {
    for (const item of BUSINESS_EDITION.items) {
      expect(item.priority).withContext(item.id).toBeDefined();
      expect(item.blocks.some((b) => b.kind === 'scale')).withContext(item.id).toBeTrue();
    }
  });

  it('gives only the business edition an executive brief', () => {
    expect(BUSINESS_EDITION.copy.brief?.length ?? 0).toBeGreaterThan(0);
    expect(TECH_EDITION.copy.brief).toBeUndefined();
  });

  it('builds the business edition from tech items and lists the rest as excluded', () => {
    const techIds = TECH_EDITION.items.map((i) => i.id);
    const businessIds = BUSINESS_EDITION.items.map((i) => i.id);
    for (const id of businessIds) {
      expect(techIds).toContain(id);
    }
    expect(BUSINESS_EDITION.excluded.length).toBe(techIds.length - businessIds.length);
  });
});
