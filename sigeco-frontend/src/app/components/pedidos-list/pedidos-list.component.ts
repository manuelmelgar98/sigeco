import { Component, OnInit } from '@angular/core';
import { interval } from 'rxjs';
import * as moment from 'moment';
import { PedidoService } from '../../services/pedido.service';
import { Pedido } from '../../models/models';
import { mensajeDeError, puedeCambiarA } from '../../models/estados-pedido';

@Component({
  selector: 'app-pedidos-list',
  templateUrl: './pedidos-list.component.html'
})
export class PedidosListComponent implements OnInit {

  pedidos: Pedido[] = [];
  ultimaActualizacion = '';
  error = '';

  constructor(private pedidoService: PedidoService) { }

  ngOnInit(): void {
    this.cargar();
    // refresco automatico para que los vendedores vean pedidos nuevos (solicitado por ventas 2022)
    interval(15000).subscribe(() => this.cargar());
  }

  cargar() {
    this.pedidoService.listar().subscribe(p => {
      this.pedidos = p;
      this.ultimaActualizacion = moment().format('HH:mm:ss');
    });
  }

  formatearFecha(fecha: string): string {
    return moment(fecha).format('DD/MM/YYYY HH:mm');
  }

  puedeCancelar(p: Pedido): boolean {
    return puedeCambiarA(p.estado, 'CANCELADO');
  }

  cancelar(p: Pedido) {
    if (confirm('¿Cancelar el pedido ' + p.folio + '?')) {
      this.error = '';
      this.pedidoService.cancelar(p.id).subscribe(
        () => this.cargar(),
        err => {
          this.error = mensajeDeError(err, 'No se pudo cancelar el pedido ' + p.folio + '.');
          this.cargar();
        });
    }
  }

  claseEstado(estado: string): string {
    switch (estado) {
      case 'NUEVO': return 'badge-primary';
      case 'ENVIADO': return 'badge-warning';
      case 'ENTREGADO': return 'badge-success';
      case 'CANCELADO': return 'badge-danger';
    }
    return 'badge-secondary';
  }
}
