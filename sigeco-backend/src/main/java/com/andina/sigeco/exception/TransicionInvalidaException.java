package com.andina.sigeco.exception;

/** El pedido no puede pasar de su estado actual al estado solicitado según RN-05. Se responde con 409. */
public class TransicionInvalidaException extends RuntimeException {

    public TransicionInvalidaException(String folio, String estadoActual, String nuevoEstado) {
        super("No se puede cambiar el pedido " + folio + " de " + estadoActual + " a " + nuevoEstado + ".");
    }
}
