package com.albedo.backend.auth.dto;

import com.albedo.backend.user.entity.Usuario;

import java.time.LocalDate;

public record UsuarioResponse(
        String run,
        String nombre,
        String apellidos,
        String correo,
        String tipoUsuario,
        LocalDate fechaNacimiento,
        String region,
        String comuna,
        String calle,
        String numeroDomicilio,
        String tipoDomicilio,
        String numeroUnidad,
        String codigoPostal
) {
    public static UsuarioResponse from(Usuario usuario) {
        return new UsuarioResponse(usuario.getRun(), usuario.getNombre(), usuario.getApellidos(),
                usuario.getCorreo(), usuario.getRol().getEtiqueta(), usuario.getFechaNacimiento(),
                usuario.getRegion(), usuario.getComuna(), usuario.getCalle(),
                usuario.getNumeroDomicilio(), usuario.getTipoDomicilio(),
                usuario.getNumeroUnidad(), usuario.getCodigoPostal());
    }
}
