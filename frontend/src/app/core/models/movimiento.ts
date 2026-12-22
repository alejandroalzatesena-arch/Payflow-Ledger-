export type TipoMovimiento = 'ABONO' | 'CARGO';

export interface Movimiento {
  id?: number;
  cuentaId?: number;
  tipo: TipoMovimiento;
  monto: number;
  moneda: string;
  descripcion?: string;
  referenciaExterna?: string;
  saldoAnterior?: number;
  saldoNuevo?: number;
  fechaOperacion?: string;
}
