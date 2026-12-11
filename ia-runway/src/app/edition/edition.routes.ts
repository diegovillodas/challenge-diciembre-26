import { Routes } from '@angular/router';
import { EditionService } from './service/edition.service';

const loadEditionPage = () =>
  import('./component/edition-page/edition-page').then((m) => m.EditionPage);

/** Edition feature routes. EditionService is scoped to this feature through route providers. */
export const EDITION_ROUTES: Routes = [
  {
    path: '',
    providers: [EditionService],
    children: [
      {
        path: 'tecnologia',
        loadComponent: loadEditionPage,
        data: { edition: 'tech' },
        title: `Edici\u00f3n Tecnolog\u00eda`,
      },
      {
        path: 'negocio',
        loadComponent: loadEditionPage,
        data: { edition: 'business' },
        title: `Edici\u00f3n Negocio`,
      },
    ],
  },
];
