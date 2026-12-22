export type EstadoFactura = 'BORRADOR' | 'EMITIDA' | 'PAGADA' | 'VENCIDA';

export interface Factura {
  id?: number;
  numeroFactura: string;
  clienteId: string;
  clienteNombre: string;
  monto: number;
  moneda: string;
  estado: EstadoFactura;
  fechaEmision?: string;
  fechaVencimiento?: string;
  fechaPago?: string;
}

export interface CrearFacturaRequest {
  numeroFactura: string;
  clienteId: string;
  clienteNombre: string;
  monto: number;
  moneda: string;
  fechaVencimiento: string;
}
