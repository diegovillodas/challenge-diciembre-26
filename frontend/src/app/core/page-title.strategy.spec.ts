import { ChangeDetectionStrategy, Component } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { Title } from '@angular/platform-browser';
import { provideRouter, RouterOutlet } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { provideCore } from './core.config';
import { APP_NAME } from './page-title.strategy';

@Component({ template: '<p>page</p>', changeDetection: ChangeDetectionStrategy.OnPush })
class PageStub {}

@Component({ imports: [RouterOutlet], template: '<router-outlet />', changeDetection: ChangeDetectionStrategy.OnPush })
class ShellStub {}

describe('PageTitleStrategy', () => {
  let harness: RouterTestingHarness;
  let title: Title;

  beforeEach(async () => {
    TestBed.configureTestingModule({
      providers: [
        provideCore(),
        provideRouter([
          { path: 'a', component: PageStub, title: 'P\u00e1gina A' },
          { path: 'sin-titulo', component: PageStub },
          { path: 'padre', component: ShellStub, title: 'Padre', children: [{ path: 'hija', component: PageStub, title: 'Hija' }] },
        ]),
      ],
    });
    harness = await RouterTestingHarness.create();
    title = TestBed.inject(Title);
  });

  it('formats the route title with the app name', async () => {
    await harness.navigateByUrl('/a');
    expect(title.getTitle()).toBe(`P\u00e1gina A \u00b7 ${APP_NAME}`);
  });

  it('falls back to the app name when the route has no title', async () => {
    await harness.navigateByUrl('/sin-titulo');
    expect(title.getTitle()).toBe(APP_NAME);
  });

  it('uses the deepest child route title', async () => {
    await harness.navigateByUrl('/padre/hija');
    expect(title.getTitle()).toBe(`Hija \u00b7 ${APP_NAME}`);
  });
});
