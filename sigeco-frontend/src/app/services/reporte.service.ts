import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { ReporteVentas } from '../models/models';

@Injectable({ providedIn: 'root' })
export class ReporteService {

  constructor(private http: HttpClient) { }

  ventasMensuales(anio: number, mes: number): Observable<ReporteVentas> {
    return this.http.get<ReporteVentas>(environment.apiUrl + '/reportes/ventas-mensuales?anio=' + anio + '&mes=' + mes);
  }
}
