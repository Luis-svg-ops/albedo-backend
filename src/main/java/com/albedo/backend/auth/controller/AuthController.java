package com.albedo.backend.auth.controller;

import com.albedo.backend.auth.dto.AuthResponse;
import com.albedo.backend.auth.dto.LoginRequest;
import com.albedo.backend.auth.dto.RegistroRequest;
import com.albedo.backend.auth.dto.UsuarioResponse;
import com.albedo.backend.auth.service.AuthService;
import com.albedo.backend.user.repository.UsuarioRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticación", description = "Registro e inicio de sesión con JWT")
public class AuthController {
    private final AuthService authService;
    private final UsuarioRepository usuarios;

    public AuthController(AuthService authService, UsuarioRepository usuarios) {
        this.authService = authService;
        this.usuarios = usuarios;
    }

    @Operation(summary = "Registrar nuevo cliente",
            description = "Público. Crea un usuario con rol ROLE_CLIENTE y devuelve su JWT.")
    @ApiResponse(responseCode = "201", description = "Usuario creado; incluye el token")
    @ApiResponse(responseCode = "400", description = "Datos inválidos")
    @ApiResponse(responseCode = "409", description = "Correo o RUN ya registrado")
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> registrar(@Valid @RequestBody RegistroRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registrar(request));
    }

    @Operation(summary = "Iniciar sesión", description = "Público. Valida correo y contraseña y devuelve un token JWT.")
    @ApiResponse(responseCode = "200", description = "Credenciales correctas; incluye el token")
    @ApiResponse(responseCode = "401", description = "Correo o contraseña incorrectos")
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @Operation(summary = "Perfil del usuario autenticado", description = "Requiere token. Devuelve los datos del dueño del token.")
    @ApiResponse(responseCode = "200", description = "Perfil del usuario")
    @ApiResponse(responseCode = "401", description = "Sin token o token inválido")
    @GetMapping("/me")
    public UsuarioResponse actual(Authentication authentication) {
        return usuarios.findByCorreoIgnoreCase(authentication.getName())
                .map(UsuarioResponse::from)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }
}
