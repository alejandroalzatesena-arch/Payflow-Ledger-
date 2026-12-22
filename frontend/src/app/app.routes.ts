import { Routes } from '@angular/router';
import { AuthGuard } from './core/guards/auth.guard';
import { LoginComponent } from './features/login/login.component';
import { DashboardComponent } from './features/dashboard/dashboard.component';
import { FacturaListComponent } from './features/facturas/factura-list.component';
import { FacturaDetailComponent } from './features/facturas/factura-detail.component';
import { WebhookListComponent } from './features/webhooks/webhook-list.component';
import { LayoutComponent } from './layout/layout.component';

export const routes: Routes = [
  { path: 'login', component: LoginComponent },
  {
    path: '',
    component: LayoutComponent,
    canActivate: [AuthGuard],
    children: [
      { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
      { path: 'dashboard', component: DashboardComponent },
      { path: 'facturas', component: FacturaListComponent },
      { path: 'facturas/:numero', component: FacturaDetailComponent },
      { path: 'webhooks', component: WebhookListComponent },
    ],
  },
  { path: '**', redirectTo: 'login' },
];
