package com.albedo.backend.order.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Datos de entrega. Para "domicilio" también se exigen región, comuna, calle y número. */
public record EntregaRequest(
        @NotBlank @Pattern(regexp = "domicilio|retiro", message = "El método debe ser domicilio o retiro.") String metodo,
        @NotBlank @Size(max = 100) String nombre,
        @NotBlank @Size(max = 120) String apellidos,
        @NotBlank @Email @Size(max = 254) String correo,
        @Size(max = 30) String telefono,
        @Size(max = 100) String region,
        @Size(max = 100) String comuna,
        @Size(max = 150) String calle,
        @Size(max = 30) String numero,
        @Size(max = 30) String unidad
) {
}
