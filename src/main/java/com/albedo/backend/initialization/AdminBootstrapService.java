package com.albedo.backend.initialization;

import com.albedo.backend.user.entity.Rol;
import com.albedo.backend.user.entity.Usuario;
import com.albedo.backend.user.repository.RolRepository;
import com.albedo.backend.user.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AdminBootstrapService {
    private final UsuarioRepository usuarios;
    private final RolRepository roles;
    private final PasswordEncoder passwordEncoder;

    public AdminBootstrapService(UsuarioRepository usuarios, RolRepository roles, PasswordEncoder passwordEncoder) {
        this.usuarios = usuarios;
        this.roles = roles;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public boolean crearSiNoExiste(String correo, String run, String nombre, String apellidos, String password) {
        exigirDato(correo, "ALBEDO_INIT_ADMIN_EMAIL");
        String correoNormalizado = correo.trim().toLowerCase(Locale.ROOT);
        if (usuarios.existsByCorreoIgnoreCase(correoNormalizado)) {
            return false;
        }

        exigirDato(run, "ALBEDO_INIT_ADMIN_RUN");
        exigirDato(nombre, "ALBEDO_INIT_ADMIN_NOMBRE");
        exigirDato(apellidos, "ALBEDO_INIT_ADMIN_APELLIDOS");
        exigirDato(password, "ALBEDO_INIT_ADMIN_PASSWORD");
        if (password.length() < 10 || password.chars().anyMatch(Character::isWhitespace)) {
            throw new IllegalStateException("La contraseña inicial debe tener al menos 10 caracteres y no contener espacios.");
        }

        String runNormalizado = run.trim().toUpperCase(Locale.ROOT);
        if (usuarios.existsByRunIgnoreCase(runNormalizado)) {
            throw new IllegalStateException("El RUN indicado ya pertenece a una cuenta; no se modificó ningún usuario.");
        }

        Usuario admin = new Usuario(runNormalizado, nombre.trim(), apellidos.trim(), correoNormalizado,
                passwordEncoder.encode(password));
        admin.getRoles().add(roles.findByNombre(Rol.ADMIN)
                .orElseThrow(() -> new IllegalStateException("No existe el rol " + Rol.ADMIN + " en la base de datos.")));
        usuarios.saveAndFlush(admin);
        return true;
    }

    private void exigirDato(String value, String variable) {
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("El bootstrap está activo; falta configurar " + variable + ".");
        }
    }
}
