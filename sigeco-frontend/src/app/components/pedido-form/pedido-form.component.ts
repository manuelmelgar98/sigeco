import { Component, OnInit } from '@angular/core';
import { FormArray, FormBuilder, FormGroup } from '@angular/forms';
import { Router } from '@angular/router';
import { ClienteService } from '../../services/cliente.service';
import { ProductoService } from '../../services/producto.service';
import { PedidoService } from '../../services/pedido.service';
import { Cliente, Producto } from '../../models/models';

@Component({
  selector: 'app-pedido-form',
  templateUrl: './pedido-form.component.html'
})
export class PedidoFormComponent implements OnInit {

  form: FormGroup;
  clientes: Cliente[] = [];
  productos: Producto[] = [];
  error = '';
  guardando = false;

  constructor(private fb: FormBuilder,
              private clienteService: ClienteService,
              private productoService: ProductoService,
              private pedidoService: PedidoService,
              private router: Router) { }

  ngOnInit(): void {
    this.form = this.fb.group({
      clienteId: [null],
      items: this.fb.array([])
    });
    this.agregarItem();

    this.clienteService.buscar('').subscribe(c => this.clientes = c);
    this.productoService.listar().subscribe(p => this.productos = p);
  }

  get items(): FormArray {
    return this.form.get('items') as FormArray;
  }

  agregarItem() {
    this.items.push(this.fb.group({ productoId: [null], cantidad: [1] }));
  }

  quitarItem(i: number) {
    this.items.removeAt(i);
  }

  precio(productoId: any): number {
    const p = this.productos.find(x => x.id == productoId);
    return p ? p.precio : 0;
  }

  get subtotal(): number {
    let s = 0;
    this.items.controls.forEach(c => s += this.precio(c.value.productoId) * c.value.cantidad);
    return s;
  }

  get clienteSeleccionado(): Cliente {
    return this.clientes.find(c => c.id == this.form.value.clienteId);
  }

  get descuento(): number {
    const c = this.clienteSeleccionado;
    if (c && c.tipo == 'MAYORISTA' && this.subtotal > 5000) {
      return this.subtotal * 0.10;
    }
    return 0;
  }

  get iva(): number {
    return (this.subtotal - this.descuento) * 0.16;
  }

  get total(): number {
    return this.subtotal - this.descuento + this.iva;
  }

  guardar() {
    this.guardando = true;
    this.error = '';
    this.pedidoService.crear(this.form.value).subscribe(p => {
      this.router.navigate(['/pedidos', p.id]);
    }, () => {
      this.error = 'Error al guardar el pedido. Intente de nuevo.';
      this.guardando = false;
    });
  }
}
