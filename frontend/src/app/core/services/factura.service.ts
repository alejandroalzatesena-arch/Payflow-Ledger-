import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Factura, CrearFacturaRequest, EstadoFactura } from '../models/factura';

const API = '/api/v1/facturas';

@Injectable({ providedIn: 'root' })
export class FacturaService {
  constructor(private http: HttpClient) {}

  listar(estado?: EstadoFactura): Observable<Factura[]> {
    const params = estado ? { estado } : {};
    return this.http.get<Factura[]>(API, { params } as any);
  }

  obtener(numeroFactura: string): Observable<Factura> {
    return this.http.get<Factura>(`${API}/${numeroFactura}`);
  }

  crear(body: CrearFacturaRequest): Observable<Factura> {
    return this.http.post<Factura>(API, body);
  }

  emitir(numeroFactura: string, fechaEmision: string): Observable<Factura> {
    return this.http.post<Factura>(`${API}/${numeroFactura}/emitir`, { fechaEmision });
  }

  pagar(numeroFactura: string, fechaPago: string): Observable<Factura> {
    return this.http.post<Factura>(`${API}/${numeroFactura}/pagar`, { fechaPago });
  }

  anular(numeroFactura: string): Observable<Factura> {
    return this.http.post<Factura>(`${API}/${numeroFactura}/anular`, {});
  }
}
