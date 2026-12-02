package com.albedo.backend.order.exception;

/** Datos de compra que no se pueden procesar (400). */
public class BoletaInvalidaException extends RuntimeException {
    public BoletaInvalidaException(String message) {
        super(message);
    }
}
