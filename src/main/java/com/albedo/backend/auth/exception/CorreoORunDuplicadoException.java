package com.albedo.backend.auth.exception;

public class CorreoORunDuplicadoException extends RuntimeException {
    public CorreoORunDuplicadoException() {
        super("El correo o RUN ya está registrado.");
    }
}
