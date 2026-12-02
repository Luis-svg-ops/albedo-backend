package com.albedo.backend.order.entity;

import com.albedo.backend.product.entity.Producto;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.math.BigDecimal;

/**
 * Línea de una boleta (tabla "detalle_boleta"): qué producto, cuántas unidades y a qué precio.
 * Guarda el nombre y el precio del momento de la compra para que la boleta no cambie si después
 * se edita el producto.
 */
@Entity
@Table(name = "detalle_boleta")
public class DetalleBoleta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "boleta_id", nullable = false)
    private Boleta boleta;

    // Si el producto se elimina del catálogo, la FK queda en NULL y la boleta conserva su nombre y precio.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "producto_id")
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private Producto producto;

    @Column(name = "producto_id_publico", nullable = false)
    private String productoIdPublico;

    @Column(name = "nombre_producto", nullable = false)
    private String nombreProducto;

    @Column(length = 60)
    private String color;

    @Column(nullable = false)
    private int cantidad;

    @Column(name = "precio_unitario", nullable = false, precision = 38, scale = 2)
    private BigDecimal precioUnitario;

    @Column(nullable = false, precision = 38, scale = 2)
    private BigDecimal subtotal;

    protected DetalleBoleta() {
        // Constructor requerido por JPA.
    }

    public DetalleBoleta(Producto producto, String color, int cantidad) {
        this.producto = producto;
        this.productoIdPublico = producto.getIdPublico();
        this.nombreProducto = producto.getNombre();
        this.color = color;
        this.cantidad = cantidad;
        this.precioUnitario = producto.getPrecio();
        this.subtotal = producto.getPrecio().multiply(BigDecimal.valueOf(cantidad));
    }

    void setBoleta(Boleta boleta) { this.boleta = boleta; }

    public Long getId() { return id; }
    public String getProductoIdPublico() { return productoIdPublico; }
    public String getNombreProducto() { return nombreProducto; }
    public String getColor() { return color; }
    public int getCantidad() { return cantidad; }
    public BigDecimal getPrecioUnitario() { return precioUnitario; }
    public BigDecimal getSubtotal() { return subtotal; }
}
