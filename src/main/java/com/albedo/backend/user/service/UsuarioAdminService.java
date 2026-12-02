package com.albedo.backend.user.service;

import com.albedo.backend.auth.dto.UsuarioResponse;
import com.albedo.backend.auth.service.AuthService;
import com.albedo.backend.user.dto.CrearUsuarioRequest;
import com.albedo.backend.user.entity.Rol;
import com.albedo.backend.user.entity.Usuario;
import com.albedo.backend.user.exception.OperacionUsuarioInvalidaException;
import com.albedo.backend.user.exception.UsuarioNoEncontradoException;
import com.albedo.backend.user.repository.RolRepository;
import com.albedo.backend.user.repository.UsuarioRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

/** Gestión de usuarios que hace el administrador: listar, crear con rol y cambiar el rol. */
@Service
public class UsuarioAdminService {

    private final UsuarioRepository usuarios;
    private final RolRepository roles;
    private final AuthService authService;

    public UsuarioAdminService(UsuarioRepository usuarios, RolRepository roles, AuthService authService) {
        this.usuarios = usuarios;
        this.roles = roles;
        this.authService = authService;
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {
        return usuarios.findAll(Sort.by("id")).stream().map(UsuarioResponse::from).toList();
    }

    @Transactional
    public UsuarioResponse crear(CrearUsuarioRequest request) {
        String rol = nombreRol(request.tipoUsuario());
        return UsuarioResponse.from(authService.crearUsuario(request.comoRegistro(), rol));
    }

    /** Cada usuario tiene un rol principal: se reemplaza el que tenía por el nuevo. */
    @Transactional
    public UsuarioResponse cambiarRol(Long id, String tipoUsuario, String correoAdmin) {
        String nombreRol = nombreRol(tipoUsuario);
        Usuario usuario = usuarios.findById(id).orElseThrow(() -> new UsuarioNoEncontradoException(id));
        if (usuario.getCorreo().equalsIgnoreCase(correoAdmin) && !Rol.ADMIN.equals(nombreRol)) {
            throw new OperacionUsuarioInvalidaException("No puedes quitarte a ti mismo el rol de administrador.");
        }
        Rol rol = roles.findByNombre(nombreRol)
                .orElseThrow(() -> new IllegalStateException("No existe el rol " + nombreRol + " en la base de datos."));
        usuario.getRoles().clear();
        usuario.getRoles().add(rol);
        return UsuarioResponse.from(usuarios.saveAndFlush(usuario));
    }

    /** Traduce la etiqueta que usa el frontend al nombre del rol en la tabla roles. */
    static String nombreRol(String tipoUsuario) {
        return switch (tipoUsuario.trim().toLowerCase(Locale.ROOT)) {
            case "cliente", "role_cliente" -> Rol.CLIENTE;
            case "vendedor", "role_vendedor" -> Rol.VENDEDOR;
            case "administrador", "admin", "role_admin" -> Rol.ADMIN;
            default -> throw new OperacionUsuarioInvalidaException(
                    "Tipo de usuario desconocido: " + tipoUsuario + ". Usa Cliente, Vendedor o Administrador.");
        };
    }
}
