import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { HTTP_INTERCEPTORS, HttpClientModule } from '@angular/common/http';

import { AppRoutingModule } from './app-routing.module';
import { AppComponent } from './app.component';
import { AuthInterceptor } from './interceptors/auth.interceptor';
import { LoginComponent } from './components/login/login.component';
import { ClientesListComponent } from './components/clientes-list/clientes-list.component';
import { ClienteFormComponent } from './components/cliente-form/cliente-form.component';
import { ProductosListComponent } from './components/productos-list/productos-list.component';
import { PedidosListComponent } from './components/pedidos-list/pedidos-list.component';
import { PedidoFormComponent } from './components/pedido-form/pedido-form.component';
import { PedidoDetalleComponent } from './components/pedido-detalle/pedido-detalle.component';
import { ReporteVentasComponent } from './components/reporte-ventas/reporte-ventas.component';

@NgModule({
  declarations: [
    AppComponent,
    LoginComponent,
    ClientesListComponent,
    ClienteFormComponent,
    ProductosListComponent,
    PedidosListComponent,
    PedidoFormComponent,
    PedidoDetalleComponent,
    ReporteVentasComponent
  ],
  imports: [
    BrowserModule,
    AppRoutingModule,
    FormsModule,
    ReactiveFormsModule,
    HttpClientModule
  ],
  providers: [
    { provide: HTTP_INTERCEPTORS, useClass: AuthInterceptor, multi: true }
  ],
  bootstrap: [AppComponent]
})
export class AppModule { }
