package com.albedo.backend.product.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.math.BigDecimal;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ProductoResponse(
        String id,
        String nombre,
        String descripcion,
        BigDecimal precio,
        String categoria,
        String imagen,
        List<ProductoColorDto> colores,
        String codigo,
        BigDecimal stock,
        BigDecimal stockCritico,
        Boolean oferta
) {
}
