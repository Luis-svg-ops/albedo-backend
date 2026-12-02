package com.albedo.backend.order.entity;

import com.albedo.backend.user.entity.Usuario;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Boleta (orden de compra) de un cliente. Tabla "boletas".
 * USUARIO 1 ── N BOLETA 1 ── N DETALLE_BOLETA
 */
@Entity
@Table(name = "boletas")
public class Boleta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(nullable = false)
    private Instant fecha;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoBoleta estado = EstadoBoleta.PENDIENTE;

    @Column(nullable = false, precision = 38, scale = 2)
    private BigDecimal total = BigDecimal.ZERO;

    @Embedded
    private Entrega entrega;

    @OneToMany(mappedBy = "boleta", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<DetalleBoleta> detalles = new ArrayList<>();

    protected Boleta() {
        // Constructor requerido por JPA.
    }

    public Boleta(Usuario usuario, Entrega entrega, Instant fecha) {
        this.usuario = usuario;
        this.entrega = entrega;
        this.fecha = fecha;
    }

    /** Agrega una línea y recalcula el total. */
    public void agregarDetalle(DetalleBoleta detalle) {
        detalle.setBoleta(this);
        detalles.add(detalle);
        total = total.add(detalle.getSubtotal());
    }

    public Long getId() { return id; }
    public Usuario getUsuario() { return usuario; }
    public Instant getFecha() { return fecha; }
    public EstadoBoleta getEstado() { return estado; }
    public void setEstado(EstadoBoleta estado) { this.estado = estado; }
    public BigDecimal getTotal() { return total; }
    public Entrega getEntrega() { return entrega; }
    public List<DetalleBoleta> getDetalles() { return detalles; }
}
