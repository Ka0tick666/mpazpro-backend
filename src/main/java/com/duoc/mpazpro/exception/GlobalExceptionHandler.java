package com.duoc.mpazpro.exception;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> manejarEstado(
            ResponseStatusException ex
    ) {
        String mensaje = ex.getReason() == null
            ? "No se pudo completar la solicitud"
            : ex.getReason();

        return ResponseEntity.status(ex.getStatusCode())
            .body(Map.of(
                "status", ex.getStatusCode().value(),
                "message", mensaje
            ));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> manejarValidacion(
            MethodArgumentNotValidException ex
    ) {
        String mensaje = ex.getBindingResult()
            .getFieldErrors()
            .stream()
            .map(e -> e.getField() + ": " + e.getDefaultMessage())
            .findFirst()
            .orElse("Datos invalidos");

        return ResponseEntity.badRequest()
            .body(Map.of(
                "status", 400,
                "message", mensaje
            ));
    }

    @ExceptionHandler(
        org.springframework.security.core.AuthenticationException.class
    )
    public ResponseEntity<Map<String, Object>> manejarAutenticacion() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
            .body(Map.of(
                "status", 401,
                "message", "Credenciales invalidas o sesion no valida"
            ));
    }

    @ExceptionHandler(
        org.springframework.security.access.AccessDeniedException.class
    )
    public ResponseEntity<Map<String, Object>> manejarAcceso() {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
            .body(Map.of(
                "status", 403,
                "message", "No tienes permisos para esta operacion"
            ));
    }
}