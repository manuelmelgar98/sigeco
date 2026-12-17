import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Cliente, Pagina } from '../models/models';

@Injectable({ providedIn: 'root' })
export class ClienteService {

  private url = environment.apiUrl + '/clientes';

  constructor(private http: HttpClient) { }

  /**
   * SIG-11: la pantalla cuenta las páginas desde 1 y la API desde 0 (Spring Data).
   * Esta es la única conversión: recibe la página como la ve el usuario (1, 2, 3…).
   */
  listar(paginaVisible: number, tamanio: number): Observable<Pagina<Cliente>> {
    const pagina = paginaVisible - 1;
    return this.http.get<Pagina<Cliente>>(this.url + '?pagina=' + pagina + '&tamanio=' + tamanio);
  }

  buscar(texto: string): Observable<Cliente[]> {
    return this.http.get<Cliente[]>(this.url + '/buscar?q=' + texto);
  }

  obtener(id: number): Observable<Cliente> {
    return this.http.get<Cliente>(this.url + '/' + id);
  }

  guardar(cliente: Cliente): Observable<Cliente> {
    if (cliente.id) {
      return this.http.put<Cliente>(this.url + '/' + cliente.id, cliente);
    }
    return this.http.post<Cliente>(this.url, cliente);
  }
}
