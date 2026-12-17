package com.andina.sigeco.exception;

import com.andina.sigeco.model.Producto;

/** RN-04: una partida pide más de lo que hay en existencia (SIG-8). Se responde con 409. */
public class ExistenciaInsuficienteException extends RuntimeException {

    public ExistenciaInsuficienteException(Producto producto, int solicitado, int disponible) {
        super("No hay existencia suficiente de " + descripcion(producto)
                + ": se pidieron " + solicitado + " y hay " + disponible + ".");
    }

    private static String descripcion(Producto producto) {
        String codigo = producto.getCodigo();
        return codigo == null ? producto.getNombre() : codigo + " " + producto.getNombre();
    }
}
