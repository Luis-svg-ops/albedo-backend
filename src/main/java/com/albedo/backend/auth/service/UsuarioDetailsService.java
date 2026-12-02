package com.albedo.backend.auth.service;

import com.albedo.backend.user.entity.Rol;
import com.albedo.backend.user.repository.UsuarioRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UsuarioDetailsService implements UserDetailsService {
    private final UsuarioRepository usuarios;

    public UsuarioDetailsService(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    @Override
    public UserDetails loadUserByUsername(String correo) throws UsernameNotFoundException {
        return usuarios.findByCorreoIgnoreCase(correo.trim())
                .map(usuario -> User.withUsername(usuario.getCorreo())
                        .password(usuario.getPasswordHash())
                        // Los nombres ya traen el prefijo ROLE_, por eso se usan como authorities.
                        .authorities(usuario.getRoles().stream().map(Rol::getNombre).toArray(String[]::new))
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException("Credenciales inválidas."));
    }
}
