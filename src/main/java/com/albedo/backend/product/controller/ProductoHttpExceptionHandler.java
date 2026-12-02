package com.albedo.backend.product.controller;

import com.albedo.backend.product.exception.ProductoDuplicadoException;
import com.albedo.backend.product.exception.ProductoInvalidoException;
import com.albedo.backend.product.exception.ProductoNoEncontradoException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(basePackageClasses = ProductoController.class)
public class ProductoHttpExceptionHandler {

    @ExceptionHandler(ProductoInvalidoException.class)
    public ResponseEntity<ApiErrorResponse> productoInvalido(ProductoInvalidoException exception) {
        return error(HttpStatus.BAD_REQUEST, "producto_invalido", exception.getMessage());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErrorResponse> cuerpoInvalido(HttpMessageNotReadableException exception) {
        return error(HttpStatus.BAD_REQUEST, "cuerpo_invalido",
                "El cuerpo de la solicitud está vacío o tiene un formato inválido.");
    }

    @ExceptionHandler(ProductoNoEncontradoException.class)
    public ResponseEntity<ApiErrorResponse> productoNoEncontrado(ProductoNoEncontradoException exception) {
        return error(HttpStatus.NOT_FOUND, "producto_no_encontrado", exception.getMessage());
    }

    @ExceptionHandler(ProductoDuplicadoException.class)
    public ResponseEntity<ApiErrorResponse> productoDuplicado(ProductoDuplicadoException exception) {
        return error(HttpStatus.CONFLICT, "producto_duplicado", exception.getMessage());
    }

    private ResponseEntity<ApiErrorResponse> error(HttpStatus status, String codigo, String mensaje) {
        return ResponseEntity.status(status).body(new ApiErrorResponse(codigo, mensaje));
    }
}
