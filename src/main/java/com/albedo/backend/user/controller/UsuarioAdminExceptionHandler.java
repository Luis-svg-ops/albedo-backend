package com.albedo.backend.user.controller;

import com.albedo.backend.product.controller.ApiErrorResponse;
import com.albedo.backend.user.exception.OperacionUsuarioInvalidaException;
import com.albedo.backend.user.exception.UsuarioNoEncontradoException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(basePackageClasses = UsuarioAdminController.class)
public class UsuarioAdminExceptionHandler {

    @ExceptionHandler(UsuarioNoEncontradoException.class)
    ResponseEntity<ApiErrorResponse> noEncontrado(UsuarioNoEncontradoException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ApiErrorResponse("usuario_no_encontrado", exception.getMessage()));
    }

    @ExceptionHandler(OperacionUsuarioInvalidaException.class)
    ResponseEntity<ApiErrorResponse> invalida(OperacionUsuarioInvalidaException exception) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ApiErrorResponse("operacion_invalida", exception.getMessage()));
    }
}
