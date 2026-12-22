import { Component, inject, OnInit } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { FacturaService } from '../../core/services/factura.service';
import { Factura, EstadoFactura } from '../../core/models/factura';

@Component({
  selector: 'app-factura-detail',
  standalone: true,
  imports: [CommonModule, DatePipe],
  template: `
    <div class="max-w-xl space-y-6">
      <div class="flex justify-between items-center">
        <h1 class="text-2xl font-bold text-slate-800">Factura {{ factura?.numeroFactura }}</h1>
        <a routerLink="/facturas" class="text-sm text-pf-blue hover:underline">Volver</a>
      </div>

      <div *ngIf="!factura && !cargando" class="text-red-600 text-sm py-8 text-center">Factura no encontrada.</div>
      <div *ngIf="cargando" class="h-40 bg-slate-100 rounded animate-pulse"></div>

      <div *ngIf="factura" class="bg-white p-6 rounded-lg border border-slate-200 shadow-sm">
        <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
          <div>
            <p class="text-xs text-slate-500 uppercase">Cliente</p>
            <p class="font-medium">{{ factura.clienteNombre }} ({{ factura.clienteId }})</p>
          </div>
          <div>
            <p class="text-xs text-slate-500 uppercase">Estado</p>
            <span class="px-2 py-1 rounded text-xs font-bold" [class]="estadoClase(factura.estado)">{{ factura.estado }}</span>
          </div>
          <div class="col-span-2">
            <p class="text-xs text-slate-500 uppercase">Monto</p>
            <p class="text-2xl font-bold">{{ factura.monto | number:'1.2-2' }} {{ factura.moneda }}</p>
          </div>
          <div>
            <p class="text-xs text-slate-500 uppercase">Vencimiento</p>
            <p>{{ factura.fechaVencimiento | date:'short' }}</p>
          </div>
          <div *ngIf="factura.fechaPago">
            <p class="text-xs text-slate-500 uppercase">Pagado en</p>
            <p>{{ factura.fechaPago | date:'short' }}</p>
          </div>
        </div>

        <div class="flex gap-2">
          <button *ngIf="factura.estado === 'BORRADOR'" (click)="accion('emitir')" class="px-4 py-2 bg-blue-600 text-white rounded-md text-sm hover:bg-blue-700">Emitir</button>
          <button *ngIf="factura.estado === 'EMITIDA'" (click)="accion('pagar')" class="px-4 py-2 bg-green-600 text-white rounded-md text-sm hover:bg-green-700">Pagar</button>
          <button *ngIf="factura.estado === 'BORRADOR' || factura.estado === 'EMITIDA'" (click)="accion('anular')" class="px-4 py-2 bg-red-600 text-white rounded-md text-sm hover:bg-red-700">Anular</button>
        </div>
        <p *ngIf="error" class="text-sm text-red-600">{{ error }}</p>
      </div>
    </div>
  `,
})
export class FacturaDetailComponent implements OnInit {
  factura = inject(FacturaService);
  route = inject(ActivatedRoute);
  router = inject(Router);

  facturaData: Factura | null = null;
  cargando = true;
  error = '';

  ngOnInit(): void {
    const numero = this.route.snapshot.paramMap.get('numero')!;
    this.factura.obtener(numero).subscribe({
      next: (f) => { this.facturaData = f; this.cargando = false; },
      error: () => { this.cargando = false; this.error = 'No se pudo cargar la factura'; },
    });
  }

  accion(tipo: 'emitir' | 'pagar' | 'anular'): void {
    if (!this.facturaData) return;
    const obs = tipo === 'emitir' ? this.factura.emitir(this.facturaData.numeroFactura, new Date().toISOString())
      : tipo === 'pagar' ? this.factura.pagar(this.facturaData.numeroFactura, new Date().toISOString())
      : this.factura.anular(this.facturaData.numeroFactura);
    obs.subscribe({
      next: (f) => { this.facturaData = f as Factura; },
      error: () => this.error = `No se pudo ${tipo} la factura`,
    });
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
