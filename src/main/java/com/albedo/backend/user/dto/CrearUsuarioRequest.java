package com.albedo.backend.user.dto;

import com.albedo.backend.auth.dto.RegistroRequest;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/** Datos con que un administrador crea un usuario y le asigna su rol. */
public record CrearUsuarioRequest(
        @NotBlank @Size(max = 20) String run,
        @NotBlank @Size(max = 100) String nombre,
        @NotBlank @Size(max = 120) String apellidos,
        @NotBlank @Email @Size(max = 254) String correo,
        @NotBlank @Size(min = 10, max = 72, message = "La contraseña debe tener entre 10 y 72 caracteres") @Pattern(regexp = "\\S+", message = "La contraseña no puede contener espacios") String contrasena,
        @NotBlank(message = "Indica el tipo de usuario: Cliente, Vendedor o Administrador") String tipoUsuario,
        LocalDate fechaNacimiento,
        String region,
        String comuna,
        String calle,
        String numeroDomicilio,
        String tipoDomicilio,
        String numeroUnidad,
        String codigoPostal
) {
    public RegistroRequest comoRegistro() {
        return new RegistroRequest(run, nombre, apellidos, correo, contrasena, fechaNacimiento, region, comuna,
                calle, numeroDomicilio, tipoDomicilio, numeroUnidad, codigoPostal);
    }
}
