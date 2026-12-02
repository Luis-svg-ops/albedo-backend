package com.albedo.backend.user.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Rol de acceso guardado en la tabla "roles".
 * Los nombres siguen la convención de Spring Security: siempre con prefijo "ROLE_".
 */
@Entity
@Table(name = "roles")
public class Rol {

    public static final String CLIENTE = "ROLE_CLIENTE";
    public static final String VENDEDOR = "ROLE_VENDEDOR";
    public static final String ADMIN = "ROLE_ADMIN";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String nombre;

    protected Rol() {
    }

    public Rol(String nombre) {
        this.nombre = nombre;
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
}
