package com.albedo.backend.auth.service;

import com.albedo.backend.auth.dto.RegistroRequest;
import com.albedo.backend.auth.exception.CorreoORunDuplicadoException;
import com.albedo.backend.user.entity.Usuario;
import com.albedo.backend.user.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UsuarioRepository usuarios;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UsuarioRepository usuarios, PasswordEncoder passwordEncoder) {
        this.usuarios = usuarios;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Usuario registrarCliente(RegistroRequest request) {
        String correo = request.correo().trim().toLowerCase(java.util.Locale.ROOT);
        String run = request.run().trim().toUpperCase(java.util.Locale.ROOT);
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
        return usuarios.saveAndFlush(usuario);
    }
}
