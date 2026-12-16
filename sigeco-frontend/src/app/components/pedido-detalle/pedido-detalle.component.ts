import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import * as moment from 'moment';
import { PedidoService } from '../../services/pedido.service';
import { Pedido } from '../../models/models';
import { mensajeDeError, puedeCambiarA } from '../../models/estados-pedido';

@Component({
  selector: 'app-pedido-detalle',
  templateUrl: './pedido-detalle.component.html'
})
export class PedidoDetalleComponent implements OnInit {

  pedido: Pedido;
  error = '';

  constructor(private route: ActivatedRoute, private pedidoService: PedidoService) { }

  ngOnInit(): void {
    this.cargar(this.route.snapshot.params['id']);
  }

  cargar(id: number) {
    this.pedidoService.obtener(id).subscribe(p => this.pedido = p);
  }

  fecha(): string {
    return moment(this.pedido.fecha).format('DD/MM/YYYY HH:mm');
  }

  puedeCambiarA(estado: string): boolean {
    return puedeCambiarA(this.pedido.estado, estado);
  }

  cambiarEstado(estado: string) {
    this.error = '';
    this.pedidoService.cambiarEstado(this.pedido.id, estado).subscribe(
      p => this.pedido = p,
      err => {
        this.error = mensajeDeError(err, 'No se pudo cambiar el estado del pedido.');
        // El pedido pudo cambiar en otra pantalla: se recarga para mostrar su estado y acciones reales
        this.cargar(this.pedido.id);
      });
  }
}
