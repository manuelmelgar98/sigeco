import { Component, OnInit } from '@angular/core';
import { ClienteService } from '../../services/cliente.service';
import { Cliente } from '../../models/models';

@Component({
  selector: 'app-clientes-list',
  templateUrl: './clientes-list.component.html'
})
export class ClientesListComponent implements OnInit {

  clientes: Cliente[] = [];
  termino = '';
  paginaActual = 1;
  totalPaginas = 0;
  tamanio = 10;
  cargando = false;

  constructor(private clienteService: ClienteService) { }

  ngOnInit(): void {
    this.cargar();
  }

  cargar() {
    this.cargando = true;
    this.clienteService.listar(this.paginaActual, this.tamanio).subscribe(resp => {
      this.clientes = resp.content;
      this.totalPaginas = resp.totalPages;
      this.cargando = false;
    }, error => {
      console.log(error);
      this.cargando = false;
    });
  }

  buscar() {
    if (this.termino == '') {
      this.cargar();
      return;
    }
    this.clienteService.buscar(this.termino).subscribe(resp => {
      this.clientes = resp;
      this.totalPaginas = 1;
    });
  }

  anterior() {
    this.paginaActual--;
    this.cargar();
  }

  siguiente() {
    this.paginaActual++;
    this.cargar();
  }
}
