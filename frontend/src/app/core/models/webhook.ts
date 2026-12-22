export type EstadoWebhook = 'PENDIENTE' | 'ENTREGADO' | 'FALLIDO';

export interface WebhookEntregado {
  id?: number;
  webhookId: string;
  evento: string;
  payloadHash?: string;
  firmaHmac?: string;
  estado: EstadoWebhook;
  intentos?: number;
  ultimoIntento?: string;
  respuesta?: string;
  error?: string;
}
