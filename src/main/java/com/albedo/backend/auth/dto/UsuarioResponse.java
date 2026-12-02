package com.albedo.backend.auth.dto;

import com.albedo.backend.user.entity.Usuario;

import java.time.LocalDate;
import java.util.List;

public record UsuarioResponse(
        Long id,
        String run,
        String nombre,
        String apellidos,
        String correo,
        String tipoUsuario,
        List<String> roles,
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
        return new UsuarioResponse(usuario.getId(), usuario.getRun(), usuario.getNombre(), usuario.getApellidos(),
                usuario.getCorreo(), usuario.getTipoUsuario(),
                usuario.getRoles().stream().map(r -> r.getNombre()).sorted().toList(),
                usuario.getFechaNacimiento(),
                usuario.getRegion(), usuario.getComuna(), usuario.getCalle(),
                usuario.getNumeroDomicilio(), usuario.getTipoDomicilio(),
                usuario.getNumeroUnidad(), usuario.getCodigoPostal());
    }
}
