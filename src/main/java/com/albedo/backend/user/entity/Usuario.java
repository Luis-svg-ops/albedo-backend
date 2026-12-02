package com.albedo.backend.user.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDate;

@Entity
@Table(name = "usuarios", uniqueConstraints = {
        @UniqueConstraint(name = "uk_usuarios_run", columnNames = "run"),
        @UniqueConstraint(name = "uk_usuarios_correo", columnNames = "correo")
})
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    private String run;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, length = 120)
    private String apellidos;

    @Column(nullable = false, length = 254)
    private String correo;

    @Column(name = "password_hash", nullable = false, length = 512)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_usuario", nullable = false, length = 20)
    private RolUsuario rol = RolUsuario.CLIENTE;

    private LocalDate fechaNacimiento;

    @Column(length = 100)
    private String region;

    @Column(length = 100)
    private String comuna;

    @Column(length = 150)
    private String calle;

    @Column(length = 30)
    private String numeroDomicilio;

    @Column(length = 50)
    private String tipoDomicilio;

    @Column(length = 30)
    private String numeroUnidad;

    @Column(length = 20)
    private String codigoPostal;

    protected Usuario() {
    }

    public Usuario(String run, String nombre, String apellidos, String correo, String passwordHash) {
        this.run = run;
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.correo = correo;
        this.passwordHash = passwordHash;
        this.rol = RolUsuario.CLIENTE;
    }

    public Long getId() { return id; }
    public String getRun() { return run; }
    public String getNombre() { return nombre; }
    public String getApellidos() { return apellidos; }
    public String getCorreo() { return correo; }
    public String getPasswordHash() { return passwordHash; }
    public RolUsuario getRol() { return rol; }
    public LocalDate getFechaNacimiento() { return fechaNacimiento; }
    public String getRegion() { return region; }
    public String getComuna() { return comuna; }
    public String getCalle() { return calle; }
    public String getNumeroDomicilio() { return numeroDomicilio; }
    public String getTipoDomicilio() { return tipoDomicilio; }
    public String getNumeroUnidad() { return numeroUnidad; }
    public String getCodigoPostal() { return codigoPostal; }

    public void setRol(RolUsuario rol) { this.rol = rol; }
    public void setFechaNacimiento(LocalDate fechaNacimiento) { this.fechaNacimiento = fechaNacimiento; }
    public void setRegion(String region) { this.region = region; }
    public void setComuna(String comuna) { this.comuna = comuna; }
    public void setCalle(String calle) { this.calle = calle; }
    public void setNumeroDomicilio(String numeroDomicilio) { this.numeroDomicilio = numeroDomicilio; }
    public void setTipoDomicilio(String tipoDomicilio) { this.tipoDomicilio = tipoDomicilio; }
    public void setNumeroUnidad(String numeroUnidad) { this.numeroUnidad = numeroUnidad; }
    public void setCodigoPostal(String codigoPostal) { this.codigoPostal = codigoPostal; }
}
