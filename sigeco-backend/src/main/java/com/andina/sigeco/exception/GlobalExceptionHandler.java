package com.andina.sigeco.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(TransicionInvalidaException.class)
    public ResponseEntity<Map<String, Object>> manejarTransicionInvalida(TransicionInvalidaException e) {
        return respuesta(e.getMessage(), HttpStatus.CONFLICT);
    }

    @ExceptionHandler(EstadoDesconocidoException.class)
    public ResponseEntity<Map<String, Object>> manejarEstadoDesconocido(EstadoDesconocidoException e) {
        return respuesta(e.getMessage(), HttpStatus.BAD_REQUEST);
    }

    private ResponseEntity<Map<String, Object>> respuesta(String mensaje, HttpStatus status) {
        Map<String, Object> body = new HashMap<>();
        body.put("mensaje", mensaje);
        return new ResponseEntity<>(body, status);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> manejarError(Exception e) {
        e.printStackTrace();
        Map<String, Object> body = new HashMap<>();
        body.put("mensaje", "Ocurrio un error, contacte a sistemas");
        return new ResponseEntity<>(body, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
