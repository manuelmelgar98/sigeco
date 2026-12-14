import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Producto } from '../models/models';

@Injectable({ providedIn: 'root' })
export class ProductoService {

  private url = environment.apiUrl + '/productos';

  constructor(private http: HttpClient) { }

  listar(): Observable<Producto[]> {
    return this.http.get<Producto[]>(this.url);
  }

  eliminar(id: number): Observable<any> {
    return this.http.delete(this.url + '/' + id);
  }
}
