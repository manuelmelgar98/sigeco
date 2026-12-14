import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { AuthGuard } from './guards/auth.guard';
import { LoginComponent } from './components/login/login.component';
import { ClientesListComponent } from './components/clientes-list/clientes-list.component';
import { ClienteFormComponent } from './components/cliente-form/cliente-form.component';
import { ProductosListComponent } from './components/productos-list/productos-list.component';
import { PedidosListComponent } from './components/pedidos-list/pedidos-list.component';
import { PedidoFormComponent } from './components/pedido-form/pedido-form.component';
import { PedidoDetalleComponent } from './components/pedido-detalle/pedido-detalle.component';
import { ReporteVentasComponent } from './components/reporte-ventas/reporte-ventas.component';

const routes: Routes = [
  { path: 'login', component: LoginComponent },
  { path: 'clientes', component: ClientesListComponent, canActivate: [AuthGuard] },
  { path: 'clientes/nuevo', component: ClienteFormComponent, canActivate: [AuthGuard] },
  { path: 'clientes/:id', component: ClienteFormComponent, canActivate: [AuthGuard] },
  { path: 'productos', component: ProductosListComponent, canActivate: [AuthGuard] },
  { path: 'pedidos', component: PedidosListComponent, canActivate: [AuthGuard] },
  { path: 'pedidos/nuevo', component: PedidoFormComponent, canActivate: [AuthGuard] },
  { path: 'pedidos/:id', component: PedidoDetalleComponent, canActivate: [AuthGuard] },
  { path: 'reportes', component: ReporteVentasComponent, canActivate: [AuthGuard] },
  { path: '', redirectTo: 'pedidos', pathMatch: 'full' },
  { path: '**', redirectTo: 'pedidos' }
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule { }
