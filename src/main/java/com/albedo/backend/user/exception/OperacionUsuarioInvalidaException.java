package com.albedo.backend.user.exception;

public class OperacionUsuarioInvalidaException extends RuntimeException {
    public OperacionUsuarioInvalidaException(String mensaje) {
        super(mensaje);
    }
}
