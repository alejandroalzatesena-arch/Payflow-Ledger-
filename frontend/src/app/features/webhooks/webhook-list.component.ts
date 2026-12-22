import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { WebhookService } from '../../core/services/webhook.service';
import { WebhookEntregado } from '../../core/models/webhook';

@Component({
  selector: 'app-webhook-list',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="space-y-6">
      <h1 class="text-2xl font-bold text-slate-800">Panel de Webhooks</h1>
      <p class="text-slate-500 text-sm">Entregas, reintentos y errores de webhooks entrantes.</p>

      <div *ngIf="cargando" class="h-48 bg-slate-100 rounded animate-pulse"></div>
      <div *ngIf="!cargando && webhooks.length === 0" class="text-slate-400 text-sm py-8 text-center">Sin entregas registradas.</div>

      <table *ngIf="!cargando && webhooks.length > 0" class="w-full text-left text-sm border border-slate-200 rounded-lg overflow-hidden">
        <thead class="bg-slate-50">
          <tr><th class="px-4 py-3 border-b text-slate-500 font-semibold">Webhook ID</th><th class="px-4 py-3 border-b text-slate-500 font-semibold">Evento</th><th class="px-4 py-3 border-b text-slate-500 font-semibold">Estado</th><th class="px-4 py-3 border-b text-slate-500 font-semibold">Intentos</th><th class="px-4 py-3 border-b text-slate-500 font-semibold">Último intento</th></tr>
        </thead>
        <tbody class="divide-y divide-slate-100">
          <tr *ngFor="let w of webhooks">
            <td class="px-4 py-3 border-b font-mono text-sm">{{ w.webhookId }}</td>
            <td class="px-4 py-3 border-b text-slate-600">{{ w.evento }}</td>
            <td class="px-4 py-3 border-b"><span class="px-2 py-1 rounded text-xs font-bold"
              [class]="estadoClase(w.estado)">{{ w.estado }}</span></td>
            <td class="px-4 py-3 border-b text-slate-600">{{ w.intentos ?? 0 }}</td>
            <td class="px-4 py-3 border-b text-slate-500">{{ w.ultimoIntento || '-' }}</td>
          </tr>
        </tbody>
      </table>
    </div>
  `,
})
export class WebhookListComponent implements OnInit {
  webhook = inject(WebhookService);
  webhooks: WebhookEntregado[] = [];
  cargando = true;

  ngOnInit(): void {
    this.webhook.listar().subscribe({
      next: (w) => { this.webhooks = w; this.cargando = false; },
      error: () => this.cargando = false,
    });
  }

  estadoClase(e: string): string {
    const base = 'px-2 py-1 rounded text-xs font-bold';
    return e === 'ENTREGADO' ? base + ' bg-green-100 text-green-700'
      : e === 'FALLIDO' ? base + ' bg-red-100 text-red-700'
      : base + ' bg-amber-100 text-amber-700';
  }
}
