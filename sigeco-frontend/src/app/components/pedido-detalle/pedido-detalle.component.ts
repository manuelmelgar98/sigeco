import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import * as moment from 'moment';
import { PedidoService } from '../../services/pedido.service';
import { Pedido } from '../../models/models';

@Component({
  selector: 'app-pedido-detalle',
  templateUrl: './pedido-detalle.component.html'
})
export class PedidoDetalleComponent implements OnInit {

  pedido: Pedido;

  constructor(private route: ActivatedRoute, private pedidoService: PedidoService) { }

  ngOnInit(): void {
    const id = this.route.snapshot.params['id'];
    this.pedidoService.obtener(id).subscribe(p => this.pedido = p);
  }

  fecha(): string {
    return moment(this.pedido.fecha).format('DD/MM/YYYY HH:mm');
  }

  cambiarEstado(estado: string) {
    this.pedidoService.cambiarEstado(this.pedido.id, estado).subscribe(p => this.pedido = p);
  }
}
