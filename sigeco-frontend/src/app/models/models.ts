export interface Cliente {
  id?: number;
  nombre: string;
  rfc: string;
  email: string;
  telefono: string;
  tipo: string;
  fechaAlta?: string;
  activo?: boolean;
}

export interface Producto {
  id?: number;
  codigo: string;
  nombre: string;
  descripcion: string;
  precio: number;
  stock: number;
  stockMinimo: number;
  activo?: boolean;
}

export interface PedidoDetalle {
  id?: number;
  producto: Producto;
  cantidad: number;
  precioUnitario: number;
  importe: number;
}

export interface Pedido {
  id?: number;
  folio: string;
  cliente: Cliente;
  fecha: string;
  estado: string;
  subtotal: number;
  iva: number;
  descuento: number;
  total: number;
  detalles: PedidoDetalle[];
}

export interface Pagina<T> {
  content: T[];
  totalPages: number;
  totalElements: number;
  number: number;
}

export interface ReporteVentas {
  periodo: string;
  fechaInicio: string;
  fechaFin: string;
  numeroPedidos: number;
  totalVentas: number;
  ticketPromedio: number;
  folios: string[];
}
