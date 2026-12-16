package com.andina.sigeco.exception;

/** Los datos para crear un pedido no son válidos (SIG-10). Se responde con 400. */
public class PedidoInvalidoException extends RuntimeException {

    public PedidoInvalidoException(String mensaje) {
        super(mensaje);
    }
}
