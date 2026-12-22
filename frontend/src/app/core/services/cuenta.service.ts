import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Movimiento } from '../models/movimiento';

const API = '/api/v1/cuentas';

interface AbonoRequest { monto: number; descripcion?: string; referenciaExterna?: string }
interface CargoRequest { monto: number; descripcion?: string; referenciaExterna?: string }

@Injectable({ providedIn: 'root' })
export class CuentaService {
  constructor(private http: HttpClient) {}

  abonar(numeroCuenta: string, body: AbonoRequest): Observable<any> {
    return this.http.post(`${API}/${numeroCuenta}/abonar`, body);
  }

  cargar(numeroCuenta: string, body: CargoRequest): Observable<any> {
    return this.http.post(`${API}/${numeroCuenta}/cargar`, body);
  }

  saldo(numeroCuenta: string): Observable<{ cantidad: number; moneda: string }> {
    return this.http.get<{ cantidad: number; moneda: string }>(`${API}/${numeroCuenta}/saldo`);
  }

  movimientos(numeroCuenta: string): Observable<Movimiento[]> {
    return this.http.get<Movimiento[]>(`${API}/${numeroCuenta}/movimientos`);
  }
}
