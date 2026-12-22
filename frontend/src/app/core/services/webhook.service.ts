import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { WebhookEntregado } from '../models/webhook';

const API = '/api/v1/webhooks';

@Injectable({ providedIn: 'root' })
export class WebhookService {
  constructor(private http: HttpClient) {}

  listar(): Observable<WebhookEntregado[]> {
    return this.http.get<WebhookEntregado[]>(API);
  }
}
