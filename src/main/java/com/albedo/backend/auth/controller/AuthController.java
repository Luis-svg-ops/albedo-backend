package com.albedo.backend.auth.controller;

import com.albedo.backend.auth.dto.AuthResponse;
import com.albedo.backend.auth.dto.LoginRequest;
import com.albedo.backend.auth.dto.RegistroRequest;
import com.albedo.backend.auth.dto.UsuarioResponse;
import com.albedo.backend.auth.service.AuthService;
import com.albedo.backend.user.repository.UsuarioRepository;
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
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    private final UsuarioRepository usuarios;

    public AuthController(AuthService authService, UsuarioRepository usuarios) {
        this.authService = authService;
        this.usuarios = usuarios;
    }

    /** Público. Crea un cliente (rol ROLE_CLIENTE) y devuelve su token. */
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> registrar(@Valid @RequestBody RegistroRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registrar(request));
    }

    /** Público. Valida correo y contraseña y devuelve un token nuevo. */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    /** Requiere token. Devuelve el perfil completo del usuario dueño del token. */
    @GetMapping("/me")
    public UsuarioResponse actual(Authentication authentication) {
        return usuarios.findByCorreoIgnoreCase(authentication.getName())
                .map(UsuarioResponse::from)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }
}
