package com.albedo.backend.initialization;

import com.albedo.backend.user.entity.Rol;
import com.albedo.backend.user.repository.RolRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Crea los roles base al arrancar si todavía no existen.
 * Se ejecuta primero para que el registro y el administrador inicial encuentren sus roles.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class DataInitializer implements CommandLineRunner {

    private final RolRepository rolRepository;

    public DataInitializer(RolRepository rolRepository) {
        this.rolRepository = rolRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        crearRolSiNoExiste(Rol.CLIENTE);
        crearRolSiNoExiste(Rol.VENDEDOR);
        crearRolSiNoExiste(Rol.ADMIN);
    }

    private Rol crearRolSiNoExiste(String nombre) {
        return rolRepository.findByNombre(nombre)
                .orElseGet(() -> rolRepository.save(new Rol(nombre)));
    }
}
