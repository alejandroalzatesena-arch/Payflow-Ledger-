import { Component, inject, OnInit } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { CuentaService } from '../../core/services/cuenta.service';
import { CsvExportService } from '../../core/services/csv-export.service';
import { Movimiento } from '../../core/models/movimiento';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, DatePipe],
  template: `
    <div class="space-y-6">
      <div class="flex justify-between items-start">
        <div>
          <h1 class="text-2xl font-bold text-slate-800">Dashboard Financiero</h1>
          <p class="text-slate-500">Saldo, movimientos recientes y exportación de datos.</p>
        </div>
        <button (click)="exportarCSV()" class="px-4 py-2 bg-pf-blue text-white rounded-md text-sm hover:bg-blue-700">
          Exportar CSV
        </button>
      </div>

      <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
        <div class="bg-white p-6 rounded-lg border border-slate-200 shadow-sm">
          <p class="text-sm text-slate-500 uppercase tracking-wider font-semibold">Saldo disponible</p>
          <div *ngIf="cargandoSaldo" class="h-10 bg-slate-200 rounded w-1/3 animate-pulse"></div>
          <div *ngIf="!cargandoSaldo && saldo" class="text-3xl font-bold text-pf-blue">
            {{ saldo.cantidad | number:'1.2-2' }} {{ saldo.moneda }}
          </div>
          <div *ngIf="!cargandoSaldo && !saldo && errorSaldo" class="text-red-600 text-sm">Error cargando saldo</div>
        </div>
      </div>

      <div class="bg-white p-6 rounded-lg border border-slate-200 shadow-sm">
        <div class="flex justify-between items-center mb-4">
          <h2 class="text-lg font-bold text-slate-800">Movimientos recientes</h2>
        </div>
        <div *ngIf="cargandoMov" class="h-32 bg-slate-100 rounded animate-pulse"></div>
        <div *ngIf="!cargandoMov && movimientos?.length === 0" class="text-slate-400 text-sm py-8 text-center">
          No hay movimientos registrados.
        </div>
        <table *ngIf="!cargandoMov && movimientos?.length > 0" class="w-full text-left text-sm">
          <thead class="bg-slate-50">
            <tr><th class="px-4 py-2 text-slate-500 font-semibold border-b">Tipo</th><th class="px-4 py-2 text-slate-500 font-semibold border-b">Monto</th><th class="px-4 py-2 text-slate-500 font-semibold border-b">Descripción</th><th class="px-4 py-2 text-slate-500 font-semibold border-b">Fecha</th></tr>
          </thead>
          <tbody class="divide-y divide-slate-100">
            <tr *ngFor="let m of movimientos">
              <td class="px-4 py-3 border-b"><span class="px-2 py-1 rounded text-xs font-bold"
                [class.bg-green-100]="m.tipo==='ABONO'" [class.text-green-700]="m.tipo==='ABONO'"
                [class.bg-red-100]="m.tipo==='CARGO'" [class.text-red-700]="m.tipo==='CARGO'">{{ m.tipo }}</span></td>
              <td class="px-4 py-3 border-b">{{ m.monto | number:'1.2-2' }} {{ m.moneda }}</td>
              <td class="px-4 py-3 border-b text-slate-600">{{ m.descripcion || '-' }}</td>
              <td class="px-4 py-3 border-b text-slate-500">{{ m.fechaOperacion | date:'short' }}</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  `,
})
export class DashboardComponent implements OnInit {
  cuenta = inject(CuentaService);
  csv = inject(CsvExportService);

  saldo: { cantidad: number; moneda: string } | null = null;
  movimientos: Movimiento[] = [];
  cargandoSaldo = true;
  cargandoMov = true;
  errorSaldo = false;

  ngOnInit(): void {
    this.cuenta.saldo('CC-1').subscribe({
      next: (s) => { this.saldo = s; this.cargandoSaldo = false; },
      error: () => { this.errorSaldo = true; this.cargandoSaldo = false; },
    });
    this.cuenta.movimientos('CC-1').subscribe({
      next: (m) => { this.movimientos = m; this.cargandoMov = false; },
      error: () => this.cargandoMov = false,
    });
  }

  exportarCSV(): void {
    this.csv.exportar(this.movimientos, 'movimientos-payflow.csv', ['tipo','monto','moneda','descripcion','fechaOperacion']);
  }
}
