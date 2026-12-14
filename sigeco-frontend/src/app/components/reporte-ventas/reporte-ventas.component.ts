import { Component } from '@angular/core';
import { ReporteService } from '../../services/reporte.service';
import { ReporteVentas } from '../../models/models';

@Component({
  selector: 'app-reporte-ventas',
  templateUrl: './reporte-ventas.component.html'
})
export class ReporteVentasComponent {

  anio = new Date().getFullYear();
  mes = new Date().getMonth() + 1;
  meses = ['Enero', 'Febrero', 'Marzo', 'Abril', 'Mayo', 'Junio', 'Julio', 'Agosto', 'Septiembre', 'Octubre', 'Noviembre', 'Diciembre'];
  reporte: ReporteVentas;

  constructor(private reporteService: ReporteService) { }

  generar() {
    this.reporteService.ventasMensuales(this.anio, this.mes).subscribe(r => this.reporte = r);
  }
}
