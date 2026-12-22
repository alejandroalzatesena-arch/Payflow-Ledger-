import { Component, inject } from '@angular/core';
import { RouterOutlet, RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from '../core/services/auth.service';

@Component({
  selector: 'app-layout',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  template: `
    <div class="min-h-screen bg-slate-50 text-slate-900">
      <nav class="bg-white border-b border-slate-200 sticky top-0 z-20">
        <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div class="flex justify-between h-16 items-center">
            <div class="flex items-center gap-2">
              <div class="w-8 h-8 rounded bg-pf-blue flex items-center justify-center text-white font-bold">P</div>
              <span class="font-semibold text-slate-800 tracking-tight">PayFlow Ledger</span>
            </div>
            <div class="flex items-center gap-4">
              <a routerLink="dashboard" routerLinkActive="text-pf-blue" class="text-sm font-medium text-slate-600 hover:text-pf-blue">Dashboard</a>
              <a routerLink="facturas" routerLinkActive="text-pf-blue" class="text-sm font-medium text-slate-600 hover:text-pf-blue">Facturas</a>
              <a routerLink="webhooks" routerLinkActive="text-pf-blue" class="text-sm font-medium text-slate-600 hover:text-pf-blue">Webhooks</a>
              <button (click)="logout()" class="text-sm font-medium text-red-600 hover:text-red-700">Cerrar sesión</button>
            </div>
          </div>
        </div>
      </nav>
      <main class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-6">
        <router-outlet></router-outlet>
      </main>
    </div>
  `,
})
export class LayoutComponent {
  auth = inject(AuthService);

  logout(): void {
    this.auth.logout();
    location.href = '/login';
  }
}
