package com.andina.sigeco.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.HashMap;
import java.util.LinkedHashMap;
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

    @ExceptionHandler(ExistenciaInsuficienteException.class)
    public ResponseEntity<Map<String, Object>> manejarExistenciaInsuficiente(ExistenciaInsuficienteException e) {
        return respuesta(e.getMessage(), HttpStatus.CONFLICT);
    }

    @ExceptionHandler(ParametroInvalidoException.class)
    public ResponseEntity<Map<String, Object>> manejarParametroInvalido(ParametroInvalidoException e) {
        return respuesta(e.getMessage(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(PedidoInvalidoException.class)
    public ResponseEntity<Map<String, Object>> manejarPedidoInvalido(PedidoInvalidoException e) {
        return respuesta(e.getMessage(), HttpStatus.BAD_REQUEST);
    }

    /** Bean Validation de un @Valid @RequestBody: 400 con un mensaje por campo (p. ej. "items[0].cantidad"). */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> manejarValidacion(MethodArgumentNotValidException e) {
        Map<String, String> errores = new LinkedHashMap<>();
        for (FieldError error : e.getBindingResult().getFieldErrors()) {
            errores.putIfAbsent(error.getField(), error.getDefaultMessage());
        }
        ResponseEntity<Map<String, Object>> respuesta = respuesta("Revisa los datos marcados.", HttpStatus.BAD_REQUEST);
        respuesta.getBody().put("errores", errores);
        return respuesta;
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
