import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { FacturaService } from '../../core/services/factura.service';
import { Factura, EstadoFactura } from '../../core/models/factura';

@Component({
  selector: 'app-factura-list',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  template: `
    <div class="space-y-6">
      <div class="flex justify-between items-center">
        <h1 class="text-2xl font-bold text-slate-800">Facturas / Cobros</h1>
        <a routerLink="nueva" class="px-4 py-2 bg-pf-blue text-white rounded-md text-sm hover:bg-blue-700">+ Nueva factura</a>
      </div>

      <div class="flex gap-2">
        <select [(ngModel)]="filtroEstado" class="px-3 py-2 border border-slate-300 rounded-md text-sm">
          <option value="">Todos los estados</option>
          <option *ngFor="let e of estados" [value]="e">{{ e }}</option>
        </select>
      </div>

      <div *ngIf="cargando" class="h-32 bg-slate-100 rounded animate-pulse"></div>
      <div *ngIf="!cargando && facturas.length === 0" class="text-slate-400 text-sm py-8 text-center">No hay facturas.</div>

      <table *ngIf="!cargando && facturas.length > 0" class="w-full text-left text-sm border border-slate-200 rounded-lg overflow-hidden">
        <thead class="bg-slate-50">
          <tr><th class="px-4 py-3 border-b text-slate-500 font-semibold">Número</th><th class="px-4 py-3 border-b text-slate-500 font-semibold">Cliente</th><th class="px-4 py-3 border-b text-slate-500 font-semibold">Monto</th><th class="px-4 py-3 border-b text-slate-500 font-semibold">Estado</th><th class="px-4 py-3 border-b text-slate-500 font-semibold">Acciones</th></tr>
        </thead>
        <tbody class="divide-y divide-slate-100">
          <tr *ngFor="let f of facturasFiltradas">
            <td class="px-4 py-3 border-b font-mono text-sm">{{ f.numeroFactura }}</td>
            <td class="px-4 py-3 border-b text-slate-600">{{ f.clienteNombre }}</td>
            <td class="px-4 py-3 border-b">{{ f.monto | number:'1.2-2' }} {{ f.moneda }}</td>
            <td class="px-4 py-3 border-b">
              <span class="px-2 py-1 rounded text-xs font-bold"
                [class]="estadoClase(f.estado)">{{ f.estado }}</span>
            </td>
            <td class="px-4 py-3 border-b">
              <a [routerLink]="'/facturas/' + f.numeroFactura" class="text-pf-blue text-sm hover:underline">Ver detalle</a>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  `,
})
export class FacturaListComponent implements OnInit {
  factura = inject(FacturaService);
  facturas: Factura[] = [];
  filtroEstado: EstadoFactura | '' = '';
  cargando = true;
  readonly estados: EstadoFactura[] = ['BORRADOR','EMITIDA','PAGADA','VENCIDA'];

  ngOnInit(): void {
    this.factura.listar().subscribe({
      next: (f) => { this.facturas = f; this.cargando = false; },
      error: () => this.cargando = false,
    });
  }

  get facturasFiltradas() {
    if (!this.filtroEstado) return this.facturas;
    return this.facturas.filter((f) => f.estado === this.filtroEstado);
  }

  estadoClase(e: EstadoFactura): string {
    const base = 'px-2 py-1 rounded text-xs font-bold';
    switch (e) {
      case 'PAGADA': return base + ' bg-green-100 text-green-700';
      case 'EMITIDA': return base + ' bg-blue-100 text-blue-700';
      case 'VENCIDA': return base + ' bg-red-100 text-red-700';
      default: return base + ' bg-slate-100 text-slate-700';
    }
  }
}
