package com.andina.sigeco.exception;

import java.util.Collection;
import java.util.TreeSet;

/** Se pidió un estado de pedido que no existe en RN-05. Se responde con 400. */
public class EstadoDesconocidoException extends RuntimeException {

    public EstadoDesconocidoException(String estado, Collection<String> validos) {
        super("El estado '" + estado + "' no existe. Estados válidos: " + String.join(", ", new TreeSet<>(validos)) + ".");
    }
}
