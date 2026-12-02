package com.albedo.backend.auth.service;

import com.albedo.backend.auth.dto.AuthResponse;
import com.albedo.backend.auth.dto.LoginRequest;
import com.albedo.backend.auth.dto.RegistroRequest;
import com.albedo.backend.auth.exception.CorreoORunDuplicadoException;
import com.albedo.backend.security.JwtService;
import com.albedo.backend.user.entity.Rol;
import com.albedo.backend.user.entity.Usuario;
import com.albedo.backend.user.repository.RolRepository;
import com.albedo.backend.user.repository.UsuarioRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

/**
 * Registro e inicio de sesión: valida duplicados, cifra la contraseña con BCrypt,
 * asigna el rol CLIENTE por defecto y entrega el token JWT en ambos casos.
 */
@Service
public class AuthService {
    private final UsuarioRepository usuarios;
    private final RolRepository roles;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final UsuarioDetailsService userDetailsService;

    public AuthService(UsuarioRepository usuarios, RolRepository roles, PasswordEncoder passwordEncoder,
                       JwtService jwtService, AuthenticationManager authenticationManager,
                       UsuarioDetailsService userDetailsService) {
        this.usuarios = usuarios;
        this.roles = roles;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
    }

    @Transactional
    public AuthResponse registrar(RegistroRequest request) {
        Usuario usuario = registrarCliente(request);
        String token = jwtService.generarToken(userDetailsService.loadUserByUsername(usuario.getCorreo()));
        return AuthResponse.of(usuario, token);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        // Si el correo no existe o la contraseña no coincide, lanza BadCredentialsException (401).
        Authentication authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(request.correo().trim(), request.contrasena()));

        Usuario usuario = usuarios.findByCorreoIgnoreCase(authentication.getName())
                .orElseThrow(() -> new BadCredentialsException("Credenciales inválidas."));
        String token = jwtService.generarToken((UserDetails) authentication.getPrincipal());
        return AuthResponse.of(usuario, token);
    }

    @Transactional
    public Usuario registrarCliente(RegistroRequest request) {
        // Todo registro público queda como cliente; otros roles solo los asigna un administrador.
        return crearUsuario(request, Rol.CLIENTE);
    }

    /** Crea un usuario con el rol indicado. Lo usan el registro público (CLIENTE) y el administrador. */
    @Transactional
    public Usuario crearUsuario(RegistroRequest request, String nombreRol) {
        String correo = request.correo().trim().toLowerCase(Locale.ROOT);
        String run = request.run().trim().toUpperCase(Locale.ROOT);
        if (usuarios.existsByCorreoIgnoreCase(correo) || usuarios.existsByRunIgnoreCase(run)) {
            throw new CorreoORunDuplicadoException();
        }
        Usuario usuario = new Usuario(run, request.nombre().trim(), request.apellidos().trim(),
                correo, passwordEncoder.encode(request.contrasena()));
        usuario.setFechaNacimiento(request.fechaNacimiento());
        usuario.setRegion(request.region());
        usuario.setComuna(request.comuna());
        usuario.setCalle(request.calle());
        usuario.setNumeroDomicilio(request.numeroDomicilio());
        usuario.setTipoDomicilio(request.tipoDomicilio());
        usuario.setNumeroUnidad(request.numeroUnidad());
        usuario.setCodigoPostal(request.codigoPostal());
        usuario.getRoles().add(roles.findByNombre(nombreRol)
                .orElseThrow(() -> new IllegalStateException("No existe el rol " + nombreRol + " en la base de datos.")));
        return usuarios.saveAndFlush(usuario);
    }
}
