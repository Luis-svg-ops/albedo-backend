package com.albedo.backend.auth.dto;

import com.albedo.backend.user.entity.Rol;
import com.albedo.backend.user.entity.Usuario;

import java.util.List;

/**
 * Respuesta de registro y login: el token JWT más los datos básicos del usuario.
 * Nunca incluye la contraseña ni su hash.
 */
public record AuthResponse(
        String token,
        String run,
        String nombre,
        String apellidos,
        String correo,
        String tipoUsuario,
        List<String> roles
) {
    public static AuthResponse of(Usuario usuario, String token) {
        List<String> roles = usuario.getRoles().stream()
                .map(Rol::getNombre)
                .sorted()
                .toList();
        return new AuthResponse(token, usuario.getRun(), usuario.getNombre(), usuario.getApellidos(),
                usuario.getCorreo(), usuario.getTipoUsuario(), roles);
    }
}
