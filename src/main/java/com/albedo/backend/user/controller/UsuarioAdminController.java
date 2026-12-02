package com.albedo.backend.user.controller;

import com.albedo.backend.auth.dto.UsuarioResponse;
import com.albedo.backend.user.dto.CambiarRolRequest;
import com.albedo.backend.user.dto.CrearUsuarioRequest;
import com.albedo.backend.user.service.UsuarioAdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Todas las rutas exigen ROLE_ADMIN (ver SecurityConfig). */
@RestController
@RequestMapping("/api/v1/usuarios")
@Tag(name = "Usuarios", description = "Gestión de usuarios y roles (solo ROLE_ADMIN)")
public class UsuarioAdminController {

    private final UsuarioAdminService service;

    public UsuarioAdminController(UsuarioAdminService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Listar usuarios")
    public List<UsuarioResponse> listar() {
        return service.listar();
    }

    @PostMapping
    @Operation(summary = "Crear usuario con rol", description = "tipoUsuario: Cliente, Vendedor o Administrador.")
    @ApiResponse(responseCode = "201", description = "Usuario creado")
    @ApiResponse(responseCode = "409", description = "Correo o RUN ya registrados")
    public ResponseEntity<UsuarioResponse> crear(@Valid @RequestBody CrearUsuarioRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(request));
    }

    @PatchMapping("/{id}/rol")
    @Operation(summary = "Cambiar rol", description = "Un administrador no puede quitarse a sí mismo el rol ADMIN.")
    @ApiResponse(responseCode = "400", description = "Rol desconocido o intento de quitarse el rol ADMIN")
    @ApiResponse(responseCode = "404", description = "El usuario no existe")
    public UsuarioResponse cambiarRol(@PathVariable Long id, @Valid @RequestBody CambiarRolRequest request,
                                      Authentication auth) {
        return service.cambiarRol(id, request.tipoUsuario(), auth.getName());
    }
}
