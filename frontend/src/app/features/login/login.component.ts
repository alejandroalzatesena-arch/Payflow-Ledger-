import { Component, inject } from '@angular/core';
import { Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [FormsModule],
  template: `
    <div class="min-h-screen flex items-center justify-center bg-slate-100">
      <div class="w-full max-w-md bg-white p-8 rounded-lg shadow border border-slate-200">
        <h2 class="text-2xl font-bold text-slate-800 mb-6 text-center">PayFlow Ledger</h2>
        <form (ngSubmit)="entrar()" class="space-y-4">
          <div>
            <label class="block text-sm font-medium text-slate-700 mb-1">Usuario</label>
            <input type="text" [(ngModel)]="creds.username" name="username" required
              class="w-full px-3 py-2 border border-slate-300 rounded-md focus:ring-2 focus:ring-pf-blue focus:outline-none">
          </div>
          <div>
            <label class="block text-sm font-medium text-slate-700 mb-1">Contraseña</label>
            <input type="password" [(ngModel)]="creds.password" name="password" required
              class="w-full px-3 py-2 border border-slate-300 rounded-md focus:ring-2 focus:ring-pf-blue focus:outline-none">
          </div>
          <button type="submit" [disabled]="cargando"
            class="w-full py-2 bg-pf-blue text-white rounded-md font-medium hover:bg-blue-700 disabled:opacity-60">
            {{ cargando ? 'Ingresando...' : 'Ingresar' }}
          </button>
          <div *ngIf="error" class="text-sm text-red-600 text-center">{{ error }}</div>
        </form>
        <p class="text-xs text-slate-500 text-center mt-4">Usuarios: admin / analista / cliente</p>
      </div>
    </div>
  `,
})
export class LoginComponent {
  auth = inject(AuthService);
  router = inject(Router);
  creds = { username: '', password: '' };
  cargando = false;
  error = '';

  entrar(): void {
    this.cargando = true;
    this.error = '';
    this.auth.login(this.creds as any).subscribe({
      next: () => this.router.navigateByUrl('/dashboard'),
      error: () => { this.cargando = false; this.error = 'Credenciales inválidas'; },
    });
  }
}
