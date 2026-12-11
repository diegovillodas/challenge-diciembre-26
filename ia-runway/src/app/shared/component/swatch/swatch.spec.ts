import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Swatch, SwatchVariant } from './swatch';

describe('Swatch', () => {
  let fixture: ComponentFixture<Swatch>;
  let host: HTMLElement;

  function render(inputs: { tone: string; number: string; caption?: string; variant?: SwatchVariant }): void {
    fixture.componentRef.setInput('tone', inputs.tone);
    fixture.componentRef.setInput('number', inputs.number);
    if (inputs.caption !== undefined) {
      fixture.componentRef.setInput('caption', inputs.caption);
    }
    if (inputs.variant !== undefined) {
      fixture.componentRef.setInput('variant', inputs.variant);
    }
    fixture.detectChanges();
  }

  beforeEach(() => {
    TestBed.configureTestingModule({ imports: [Swatch] });
    fixture = TestBed.createComponent(Swatch);
    host = fixture.nativeElement as HTMLElement;
  });

  it('is decorative and exposes the tone as a custom property', () => {
    render({ tone: 'sand', number: '01' });
    expect(host.getAttribute('aria-hidden')).toBe('true');
    expect(host.style.getPropertyValue('--tone')).toBe('var(--tone-sand)');
    render({ tone: 'oxblood', number: '01' });
    expect(host.style.getPropertyValue('--tone')).toBe('var(--tone-oxblood)');
  });

  it('uses the card variant by default', () => {
    render({ tone: 'sage', number: '02' });
    expect(host.classList.contains('swatch--card')).toBeTrue();
    expect(host.classList.contains('swatch--panel')).toBeFalse();
  });

  it('switches to the panel variant', () => {
    render({ tone: 'sage', number: '02', variant: 'panel' });
    expect(host.classList.contains('swatch--panel')).toBeTrue();
    expect(host.classList.contains('swatch--card')).toBeFalse();
  });

  it('renders the number and hides the caption when empty', () => {
    render({ tone: 'ecru', number: '05' });
    expect(host.querySelector('.swatch__number')?.textContent?.trim()).toBe('05');
    expect(host.querySelector('.swatch__caption')).toBeNull();
  });

  it('renders the caption when provided', () => {
    render({ tone: 'ecru', number: '05', caption: 'Alibaba Qwen' });
    expect(host.querySelector('.swatch__caption')?.textContent?.trim()).toBe('Alibaba Qwen');
  });
});
