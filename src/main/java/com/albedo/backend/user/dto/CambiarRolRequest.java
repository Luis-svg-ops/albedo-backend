package com.albedo.backend.user.dto;

import jakarta.validation.constraints.NotBlank;

/** Acepta "Cliente", "Vendedor" o "Administrador" (o el nombre técnico ROLE_...). */
public record CambiarRolRequest(@NotBlank String tipoUsuario) { }
