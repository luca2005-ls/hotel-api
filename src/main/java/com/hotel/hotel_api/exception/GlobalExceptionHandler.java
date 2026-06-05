package com.hotel.hotel_api.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, String>> handleRuntimeException(RuntimeException ex) {
        Map<String, String> respuesta = new HashMap<>();
        respuesta.put("mensaje", ex.getMessage());


        if (ex.getMessage().toLowerCase().contains("no encontrada")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(respuesta);
        }

        else if (ex.getMessage().toLowerCase().contains("conflicto")) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(respuesta);
        }

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(respuesta);
    }
}