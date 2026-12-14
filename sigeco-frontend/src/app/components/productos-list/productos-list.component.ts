import { Component, OnInit } from '@angular/core';
import { ProductoService } from '../../services/producto.service';
import { Producto } from '../../models/models';

@Component({
  selector: 'app-productos-list',
  templateUrl: './productos-list.component.html'
})
export class ProductosListComponent implements OnInit {

  productos: Producto[] = [];

  constructor(private productoService: ProductoService) { }

  ngOnInit(): void {
    this.cargar();
  }

  cargar() {
    this.productoService.listar().subscribe(p => this.productos = p);
  }

  eliminar(p: Producto) {
    if (confirm('¿Dar de baja ' + p.nombre + '?')) {
      this.productoService.eliminar(p.id).subscribe(() => this.cargar());
    }
  }
}
