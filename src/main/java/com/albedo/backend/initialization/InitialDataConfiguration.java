package com.albedo.backend.initialization;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class InitialDataConfiguration {

    @Bean
    @ConditionalOnProperty(prefix = "albedo.init.products", name = "enabled", havingValue = "true")
    CommandLineRunner initializeProducts(ProductoSeedService initializer) {
        return args -> initializer.cargarProductosFaltantes();
    }

    @Bean
    @ConditionalOnProperty(prefix = "albedo.init.admin", name = "enabled", havingValue = "true")
    CommandLineRunner initializeAdmin(
            AdminBootstrapService bootstrap,
            @Value("${ALBEDO_INIT_ADMIN_EMAIL:}") String correo,
            @Value("${ALBEDO_INIT_ADMIN_RUN:}") String run,
            @Value("${ALBEDO_INIT_ADMIN_NOMBRE:}") String nombre,
            @Value("${ALBEDO_INIT_ADMIN_APELLIDOS:}") String apellidos,
            @Value("${ALBEDO_INIT_ADMIN_PASSWORD:}") String password
    ) {
        return args -> bootstrap.crearSiNoExiste(correo, run, nombre, apellidos, password);
    }
}
