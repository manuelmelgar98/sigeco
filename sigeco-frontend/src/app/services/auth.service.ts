import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../environments/environment';

@Injectable({ providedIn: 'root' })
export class AuthService {

  constructor(private http: HttpClient) { }

  login(usuario: string, password: string): Promise<any> {
    return this.http.post<any>(environment.apiUrl + '/auth/login', { usuario, password })
      .toPromise()
      .then(resp => {
        localStorage.setItem('token', resp.token);
        localStorage.setItem('usuario', resp.usuario);
        return resp;
      });
  }

  logout() {
    localStorage.removeItem('token');
    localStorage.removeItem('usuario');
  }

  getToken(): string {
    return localStorage.getItem('token');
  }

  getUsuario(): string {
    return localStorage.getItem('usuario');
  }

  estaLogueado(): boolean {
    return this.getToken() != null;
  }
}
