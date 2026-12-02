package com.albedo.backend.order.exception;

/** La boleta no existe o el usuario no tiene permiso para verla (404). */
public class BoletaNoEncontradaException extends RuntimeException {
    public BoletaNoEncontradaException(Long id) {
        super("No se encontró la boleta " + id + ".");
    }
}
