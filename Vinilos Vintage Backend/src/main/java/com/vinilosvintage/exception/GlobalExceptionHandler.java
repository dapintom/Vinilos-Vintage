package com.vinilosvintage.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.Map;
import java.util.LinkedHashMap;
import org.springframework.web.bind.MethodArgumentNotValidException;

@RestControllerAdvice

public class GlobalExceptionHandler {
    private ResponseEntity<Map<String, Object>> respuesta(HttpStatusCode estado, String mensaje) {
        return ResponseEntity.status(estado).body(Map.of("status", estado.value(), "mensaje", mensaje));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> validacion(MethodArgumentNotValidException e) {
        Map<String, String> errores = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors().forEach(error -> errores.putIfAbsent(error.getField(), error.getDefaultMessage()));
        return ResponseEntity.badRequest().body(Map.of("status", 400, "mensaje", "Datos inválidos", "errores", errores));
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, Object>> noEncontrado(ResourceNotFoundException e) {
        return respuesta(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<Map<String, Object>> solicitudIncorrecta(BadRequestException e) {
        return respuesta(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> jsonIncorrecto(HttpMessageNotReadableException e) {
        return respuesta(HttpStatus.BAD_REQUEST, "Cuerpo de solicitud inválido");
    }

    @ExceptionHandler({
        ConflictException.class, DataIntegrityViolationException.class
    })
    public ResponseEntity<Map<String, Object>> conflicto(RuntimeException e) {
        return respuesta(HttpStatus.CONFLICT, e instanceof ConflictException ? e.getMessage() : "Registro relacionado o duplicado");
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> estadoHttp(ResponseStatusException e) {
        String mensaje = e.getReason();
        if (mensaje == null) {
            mensaje = switch (e.getStatusCode().value()) {
                case 401 -> "Debes iniciar sesión";
                case 403 -> "No tienes permisos para esta operación";
                default -> "No se pudo completar la solicitud";
            };
        }
        return respuesta(e.getStatusCode(), mensaje);
    }

}
