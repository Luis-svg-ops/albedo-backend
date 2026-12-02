package com.albedo.backend.product.dto;

import java.math.BigDecimal;
import java.util.List;

public class ProductoPatchRequest {

    private String nombre;
    private boolean nombrePresente;
    private String descripcion;
    private boolean descripcionPresente;
    private BigDecimal precio;
    private boolean precioPresente;
    private String categoria;
    private boolean categoriaPresente;
    private String imagen;
    private boolean imagenPresente;
    private List<ProductoColorDto> colores;
    private boolean coloresPresente;
    private String codigo;
    private boolean codigoPresente;
    private BigDecimal stock;
    private boolean stockPresente;
    private Object stockCritico;
    private boolean stockCriticoPresente;
    private Boolean oferta;
    private boolean ofertaPresente;

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombrePresente = true;
        this.nombre = nombre;
    }

    public boolean nombrePresente() {
        return nombrePresente;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcionPresente = true;
        this.descripcion = descripcion;
    }

    public boolean descripcionPresente() {
        return descripcionPresente;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precioPresente = true;
        this.precio = precio;
    }

    public boolean precioPresente() {
        return precioPresente;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoriaPresente = true;
        this.categoria = categoria;
    }

    public boolean categoriaPresente() {
        return categoriaPresente;
    }

    public String getImagen() {
        return imagen;
    }

    public void setImagen(String imagen) {
        this.imagenPresente = true;
        this.imagen = imagen;
    }

    public boolean imagenPresente() {
        return imagenPresente;
    }

    public List<ProductoColorDto> getColores() {
        return colores;
    }

    public void setColores(List<ProductoColorDto> colores) {
        this.coloresPresente = true;
        this.colores = colores;
    }

    public boolean coloresPresente() {
        return coloresPresente;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigoPresente = true;
        this.codigo = codigo;
    }

    public boolean codigoPresente() {
        return codigoPresente;
    }

    public BigDecimal getStock() {
        return stock;
    }

    public void setStock(BigDecimal stock) {
        this.stockPresente = true;
        this.stock = stock;
    }

    public boolean stockPresente() {
        return stockPresente;
    }

    public Object getStockCritico() {
        return stockCritico;
    }

    public void setStockCritico(Object stockCritico) {
        this.stockCriticoPresente = true;
        this.stockCritico = stockCritico;
    }

    public boolean stockCriticoPresente() {
        return stockCriticoPresente;
    }

    public Boolean getOferta() {
        return oferta;
    }

    public void setOferta(Boolean oferta) {
        this.ofertaPresente = true;
        this.oferta = oferta;
    }

    public boolean ofertaPresente() {
        return ofertaPresente;
    }
}
