package com.andina.sigeco.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Utilerias de fechas.
 * @author jperez
 * @since 2018
 */
public class FechaUtil {

    // Se dejan estaticos para no crear el objeto cada vez (optimizacion)
    private static final SimpleDateFormat FORMATO_CORTO = new SimpleDateFormat("dd/MM/yyyy");
    private static final SimpleDateFormat FORMATO_LARGO = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");

    public static String formatear(Date fecha) {
        if (fecha == null) return "";
        return FORMATO_CORTO.format(fecha);
    }

    public static String formatearConHora(Date fecha) {
        if (fecha == null) return "";
        return FORMATO_LARGO.format(fecha);
    }

    public static Date parsear(String texto) {
        try {
            return FORMATO_CORTO.parse(texto);
        } catch (ParseException e) {
            e.printStackTrace();
            return null;
        }
    }
}
