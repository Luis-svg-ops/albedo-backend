package com.albedo.backend.auth.controller;

import com.albedo.backend.auth.exception.CorreoORunDuplicadoException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class AuthExceptionHandler {
    @ExceptionHandler(CorreoORunDuplicadoException.class)
    ResponseEntity<ErrorResponse> duplicado(CorreoORunDuplicadoException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorResponse("usuario_duplicado", exception.getMessage()));
    }

    @ExceptionHandler(BadCredentialsException.class)
    ResponseEntity<ErrorResponse> credencialesInvalidas() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new ErrorResponse("credenciales_invalidas", "Correo o contraseña incorrectos."));
    }

    public record ErrorResponse(String codigo, String mensaje) { }
}
