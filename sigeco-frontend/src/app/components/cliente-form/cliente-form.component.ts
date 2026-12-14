import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { ClienteService } from '../../services/cliente.service';
import { Cliente } from '../../models/models';

@Component({
  selector: 'app-cliente-form',
  templateUrl: './cliente-form.component.html'
})
export class ClienteFormComponent implements OnInit {

  cliente: Cliente = { nombre: '', rfc: '', email: '', telefono: '', tipo: 'MENUDEO' };
  error = '';

  constructor(private clienteService: ClienteService, private route: ActivatedRoute, private router: Router) { }

  ngOnInit(): void {
    const id = this.route.snapshot.params['id'];
    if (id) {
      this.clienteService.obtener(id).subscribe(c => this.cliente = c);
    }
  }

  guardar() {
    this.clienteService.guardar(this.cliente).subscribe(() => {
      alert('Cliente guardado');
      this.router.navigate(['/clientes']);
    }, () => this.error = 'No se pudo guardar el cliente');
  }
}
