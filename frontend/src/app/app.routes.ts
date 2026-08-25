import { Routes } from '@angular/router'
import { guestGuard, roleGuard } from './core/auth/auth.guards'

export const appRoutes: Routes = [
  {
    path: 'login',
    canActivate: [guestGuard],
    loadComponent: () => import('./features/login/login-page.component').then((module) => module.LoginPageComponent),
  },
  {
    path: 'app',
    canActivate: [roleGuard('USER')],
    loadComponent: () => import('./features/user-dashboard/user-dashboard.component')
      .then((module) => module.UserDashboardComponent),
  },
  {
    path: 'admin',
    canActivate: [roleGuard('ADMIN')],
    loadComponent: () => import('./features/admin-dashboard/admin-dashboard.component')
      .then((module) => module.AdminDashboardComponent),
  },
  { path: '', pathMatch: 'full', redirectTo: 'login' },
  { path: '**', redirectTo: 'login' },
]
