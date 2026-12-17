package com.andina.sigeco.exception;

/** Un parámetro de la petición está fuera de rango, por ejemplo la paginación (SIG-11). Se responde con 400. */
public class ParametroInvalidoException extends RuntimeException {

    public ParametroInvalidoException(String mensaje) {
        super(mensaje);
    }
}
