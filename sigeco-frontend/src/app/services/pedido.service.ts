import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Pedido } from '../models/models';

@Injectable({ providedIn: 'root' })
export class PedidoService {

  private url = environment.apiUrl + '/pedidos';

  constructor(private http: HttpClient) { }

  listar(): Observable<Pedido[]> {
    return this.http.get<Pedido[]>(this.url);
  }

  obtener(id: number): Observable<Pedido> {
    return this.http.get<Pedido>(this.url + '/' + id);
  }

  crear(request: any): Observable<Pedido> {
    return this.http.post<Pedido>(this.url, request);
  }

  cambiarEstado(id: number, estado: string): Observable<Pedido> {
    return this.http.put<Pedido>(this.url + '/' + id + '/estado?estado=' + estado, {});
  }

  cancelar(id: number): Observable<Pedido> {
    return this.http.put<Pedido>(this.url + '/' + id + '/cancelar', {});
  }
}
