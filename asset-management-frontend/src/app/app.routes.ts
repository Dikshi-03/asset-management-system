import { Routes } from '@angular/router';

import { Layout } from './layout/layout';
import { Login } from './auth/login/login';
import { Dashboard } from './dashboard/dashboard';
import { RequestForm } from './request-form/request-form';
import { Assets } from './assets/assets';
import { Users } from './users/users';
import { HistoryComponent } from './history/history';
import { RequestHistoryComponent } from './requesthistory/requesthistory';
import { authGuard } from './auth/auth-guard';

export const routes: Routes = [
  {
    path: 'login',
    component: Login
  },
  {
    path: '',
    component: Layout,
    canActivate: [authGuard],
    children: [
      { path: '', component: Dashboard },
      { path: 'request-form', component: RequestForm },
      { path: 'assets', component: Assets },
      { path: 'users', component: Users },
      { path: 'history', component: HistoryComponent },
      { path: 'history/:id', component: RequestHistoryComponent }
    ]
  },
  {
    path: '**',
    redirectTo: 'login'
  }
];