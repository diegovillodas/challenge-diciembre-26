import { Routes } from '@angular/router';
import { EDITION_ROUTES } from '../edition/edition.routes';
import { MainLayout } from './component/main-layout/main-layout';

const DEFAULT_PATH = 'tecnologia';

/**
 * Base structure: MainLayout frame, root redirect, feature routes as children
 * and the wildcard 404 as the last entry.
 */
export const LAYOUT_ROUTES: Routes = [
  {
    path: '',
    component: MainLayout,
    children: [
      { path: '', pathMatch: 'full', redirectTo: DEFAULT_PATH },
      ...EDITION_ROUTES,
      {
        path: '**',
        loadComponent: () => import('./component/not-found/not-found').then((m) => m.NotFound),
        title: `P\u00e1gina no encontrada`,
      },
    ],
  },
];
