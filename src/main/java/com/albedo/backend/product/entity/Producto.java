package com.albedo.backend.product.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "productos",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_productos_id_publico",
                columnNames = "id_publico"
        )
)
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(name = "id_publico", nullable = false)
    private String idPublico;

    @NotBlank
    @Column(nullable = false)
    private String nombre;

    @NotNull
    @Column(nullable = false, columnDefinition = "text")
    private String descripcion;

    @NotNull
    @DecimalMin("0.0")
    @Column(nullable = false)
    private BigDecimal precio;

    // Muchos productos pertenecen a una categoría (FK categoria_id → categorias.id).
    @NotNull
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    @NotBlank
    @Column(nullable = false, columnDefinition = "text")
    private String imagen;

    @OneToMany(
            mappedBy = "producto",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @OrderBy("orden ASC")
    private List<ProductoColor> colores = new ArrayList<>();

    @Column
    private String codigo;

    @Column
    private BigDecimal stock;

    @Column(name = "stock_critico")
    private BigDecimal stockCritico;

    @Column
    private Boolean oferta;

    protected Producto() {
        // Constructor requerido por JPA.
    }

    public Producto(
            String idPublico,
            String nombre,
            String descripcion,
            BigDecimal precio,
            Categoria categoria,
            String imagen
    ) {
        this.idPublico = idPublico;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precio = precio;
        this.categoria = categoria;
        this.imagen = imagen;
    }

    public Long getId() {
        return id;
    }

    public String getIdPublico() {
        return idPublico;
    }

    public void setIdPublico(String idPublico) {
        this.idPublico = idPublico;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public String getImagen() {
        return imagen;
    }

    public void setImagen(String imagen) {
        this.imagen = imagen;
    }

    public List<ProductoColor> getColores() {
        return colores;
    }

    public void setColores(List<ProductoColor> colores) {
        List<ProductoColor> nuevosColores = colores == null
                ? List.of()
                : new ArrayList<>(colores);

        for (ProductoColor colorActual : new ArrayList<>(this.colores)) {
            if (!nuevosColores.contains(colorActual)) {
                this.colores.remove(colorActual);
                colorActual.setProducto(null);
            }
        }

        for (int i = 0; i < nuevosColores.size(); i++) {
            ProductoColor color = nuevosColores.get(i);
            color.setProducto(this);
            color.setOrden(i);
            if (!this.colores.contains(color)) {
                this.colores.add(color);
            }
        }
        this.colores.sort((primero, segundo) ->
                Integer.compare(primero.getOrden(), segundo.getOrden()));
    }

    public void addColor(ProductoColor color) {
        color.setProducto(this);
        color.setOrden(colores.size());
        colores.add(color);
    }

    public void removeColor(ProductoColor color) {
        if (colores.remove(color)) {
            color.setProducto(null);
            for (int i = 0; i < colores.size(); i++) {
                colores.get(i).setOrden(i);
            }
        }
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public BigDecimal getStock() {
        return stock;
    }

    public void setStock(BigDecimal stock) {
        this.stock = stock;
    }

    public BigDecimal getStockCritico() {
        return stockCritico;
    }

    public void setStockCritico(BigDecimal stockCritico) {
        this.stockCritico = stockCritico;
    }

    public Boolean getOferta() {
        return oferta;
    }

    public void setOferta(Boolean oferta) {
        this.oferta = oferta;
    }
}
