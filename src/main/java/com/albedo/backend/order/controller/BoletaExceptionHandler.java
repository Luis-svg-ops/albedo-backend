package com.albedo.backend.order.controller;

import com.albedo.backend.order.exception.BoletaInvalidaException;
import com.albedo.backend.order.exception.BoletaNoEncontradaException;
import com.albedo.backend.order.exception.StockInsuficienteException;
import com.albedo.backend.product.controller.ApiErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(basePackageClasses = BoletaController.class)
public class BoletaExceptionHandler {

    @ExceptionHandler(BoletaInvalidaException.class)
    ResponseEntity<ApiErrorResponse> invalida(BoletaInvalidaException exception) {
        return error(HttpStatus.BAD_REQUEST, "boleta_invalida", exception.getMessage());
    }

    @ExceptionHandler(StockInsuficienteException.class)
    ResponseEntity<ApiErrorResponse> sinStock(StockInsuficienteException exception) {
        return error(HttpStatus.CONFLICT, "stock_insuficiente", exception.getMessage());
    }

    @ExceptionHandler(BoletaNoEncontradaException.class)
    ResponseEntity<ApiErrorResponse> noEncontrada(BoletaNoEncontradaException exception) {
        return error(HttpStatus.NOT_FOUND, "boleta_no_encontrada", exception.getMessage());
    }

    private ResponseEntity<ApiErrorResponse> error(HttpStatus status, String codigo, String mensaje) {
        return ResponseEntity.status(status).body(new ApiErrorResponse(codigo, mensaje));
    }
}
