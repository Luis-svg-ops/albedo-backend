package com.albedo.backend.order.exception;

/** No hay unidades suficientes de un producto (409). */
public class StockInsuficienteException extends RuntimeException {
    public StockInsuficienteException(String producto) {
        super("No hay stock suficiente de " + producto + ".");
    }
}
