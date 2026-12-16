// RN-05: transiciones permitidas del pedido. Debe coincidir con PedidoService.TRANSICIONES del backend,
// que es quien valida; aqui solo se usa para no ofrecer acciones que el backend va a rechazar.
const TRANSICIONES: { [estado: string]: string[] } = {
  NUEVO: ['ENVIADO', 'CANCELADO'],
  ENVIADO: ['ENTREGADO', 'CANCELADO'],
  ENTREGADO: [],
  CANCELADO: []
};

export function puedeCambiarA(estadoActual: string, nuevoEstado: string): boolean {
  return (TRANSICIONES[estadoActual] || []).includes(nuevoEstado);
}

export function mensajeDeError(err: any, porDefecto: string): string {
  return (err && err.error && err.error.mensaje) || porDefecto;
}
