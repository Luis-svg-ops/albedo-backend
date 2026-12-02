package com.albedo.backend.product.exception;

public class ProductoNoEncontradoException extends RuntimeException {

    public ProductoNoEncontradoException(String id) {
        super("No existe el producto con id '" + id + "'.");
    }
}
