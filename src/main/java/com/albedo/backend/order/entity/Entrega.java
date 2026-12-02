package com.albedo.backend.order.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/** Datos de despacho o retiro guardados junto a la boleta (mismas columnas de la tabla "boletas"). */
@Embeddable
public class Entrega {

    @Column(name = "entrega_metodo", nullable = false, length = 20)
    private String metodo;

    @Column(name = "entrega_nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "entrega_apellidos", nullable = false, length = 120)
    private String apellidos;

    @Column(name = "entrega_correo", nullable = false, length = 254)
    private String correo;

    @Column(name = "entrega_telefono", length = 30)
    private String telefono;

    @Column(name = "entrega_region", length = 100)
    private String region;

    @Column(name = "entrega_comuna", length = 100)
    private String comuna;

    @Column(name = "entrega_calle", length = 150)
    private String calle;

    @Column(name = "entrega_numero", length = 30)
    private String numero;

    @Column(name = "entrega_unidad", length = 30)
    private String unidad;

    protected Entrega() {
        // Constructor requerido por JPA.
    }

    public Entrega(String metodo, String nombre, String apellidos, String correo, String telefono,
                   String region, String comuna, String calle, String numero, String unidad) {
        this.metodo = metodo;
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.correo = correo;
        this.telefono = telefono;
        this.region = region;
        this.comuna = comuna;
        this.calle = calle;
        this.numero = numero;
        this.unidad = unidad;
    }

    public String getMetodo() { return metodo; }
    public String getNombre() { return nombre; }
    public String getApellidos() { return apellidos; }
    public String getCorreo() { return correo; }
    public String getTelefono() { return telefono; }
    public String getRegion() { return region; }
    public String getComuna() { return comuna; }
    public String getCalle() { return calle; }
    public String getNumero() { return numero; }
    public String getUnidad() { return unidad; }
}
