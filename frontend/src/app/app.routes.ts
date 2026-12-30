import { Routes } from '@angular/router';

export const routes: Routes = [
  { path: '', redirectTo: 'habitaciones', pathMatch: 'full' },
  { path: 'habitaciones', loadComponent: () => import('./components/habitaciones/habitaciones').then(m => m.Habitaciones) },
  { path: '**', redirectTo: 'habitaciones' }
];
