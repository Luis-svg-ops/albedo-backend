package com.albedo.backend.product.mapper;

import com.albedo.backend.product.dto.ProductoColorDto;
import com.albedo.backend.product.dto.ProductoCreateRequest;
import com.albedo.backend.product.dto.ProductoPatchRequest;
import com.albedo.backend.product.dto.ProductoResponse;
import com.albedo.backend.product.entity.Producto;
import com.albedo.backend.product.entity.ProductoColor;
import com.albedo.backend.product.exception.ProductoInvalidoException;
import com.albedo.backend.product.service.CategoriaService;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class ProductoMapper {

    private final CategoriaService categorias;

    public ProductoMapper(CategoriaService categorias) {
        this.categorias = categorias;
    }

    public Producto toEntity(ProductoCreateRequest request) {
        if (request == null) {
            throw invalid("El cuerpo del producto es obligatorio.");
        }
        if (request.getColores() == null) {
            throw invalid("El campo colores es obligatorio y debe ser una lista.");
        }

        BigDecimal precio = validarImporte(request.getPrecio(), "precio", true);
        BigDecimal stock = validarImporte(request.getStock(), "stock", false);
        BigDecimal stockCritico = validarImporte(
                normalizarStockCritico(request.getStockCritico()), "stockCritico", false);

        Producto producto = new Producto(
                textoObligatorio(request.getId(), "id"),
                textoObligatorio(request.getNombre(), "nombre"),
                textoNoNulo(request.getDescripcion(), "descripcion"),
                precio,
                categorias.obtenerOCrear(textoObligatorio(request.getCategoria(), "categoria")),
                textoObligatorio(request.getImagen(), "imagen")
        );
        producto.setColores(mapColors(request.getColores()));
        producto.setCodigo(request.getCodigo());
        producto.setStock(stock);
        producto.setStockCritico(stockCritico);
        producto.setOferta(request.getOferta());
        return producto;
    }

    public void applyPatch(Producto producto, ProductoPatchRequest patch) {
        if (patch == null) {
            throw invalid("El cuerpo de actualización es obligatorio.");
        }

        if (patch.nombrePresente()) {
            producto.setNombre(textoObligatorio(patch.getNombre(), "nombre"));
        }
        if (patch.descripcionPresente()) {
            producto.setDescripcion(textoNoNulo(patch.getDescripcion(), "descripcion"));
        }
        if (patch.precioPresente()) {
            producto.setPrecio(validarImporte(patch.getPrecio(), "precio", true));
        }
        if (patch.categoriaPresente()) {
            producto.setCategoria(categorias.obtenerOCrear(textoObligatorio(patch.getCategoria(), "categoria")));
        }
        if (patch.imagenPresente()) {
            producto.setImagen(textoObligatorio(patch.getImagen(), "imagen"));
        }
        if (patch.coloresPresente()) {
            if (patch.getColores() == null) {
                throw invalid("El campo colores no acepta null; envía una lista vacía para borrarlos.");
            }
            producto.setColores(mapColors(patch.getColores()));
        }
        if (patch.codigoPresente()) {
            producto.setCodigo(patch.getCodigo());
        }
        if (patch.stockPresente()) {
            producto.setStock(validarImporte(patch.getStock(), "stock", false));
        }
        if (patch.stockCriticoPresente()) {
            producto.setStockCritico(validarImporte(
                    normalizarStockCritico(patch.getStockCritico()), "stockCritico", false));
        }
        if (patch.ofertaPresente()) {
            producto.setOferta(patch.getOferta());
        }
    }

    public ProductoResponse toResponse(Producto producto) {
        List<ProductoColorDto> colores = producto.getColores().stream()
                .map(color -> new ProductoColorDto(
                        color.getNombre(), color.getColor(), color.getImagen()))
                .toList();

        return new ProductoResponse(
                producto.getIdPublico(),
                producto.getNombre(),
                producto.getDescripcion(),
                producto.getPrecio(),
                producto.getCategoria().getNombre(),
                producto.getImagen(),
                colores,
                producto.getCodigo(),
                producto.getStock(),
                producto.getStockCritico(),
                producto.getOferta()
        );
    }

    private List<ProductoColor> mapColors(List<ProductoColorDto> colors) {
        return colors.stream().map(colorDto -> {
            if (colorDto == null) {
                throw invalid("Los elementos de colores no pueden ser null.");
            }
            return new ProductoColor(
                    textoObligatorio(colorDto.nombre(), "colores.nombre"),
                    textoObligatorio(colorDto.color(), "colores.color"),
                    textoObligatorio(colorDto.imagen(), "colores.imagen")
            );
        }).toList();
    }

    private BigDecimal normalizarStockCritico(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof BigDecimal decimal) {
            return decimal;
        }
        if (value instanceof Number number) {
            try {
                return new BigDecimal(number.toString());
            } catch (NumberFormatException exception) {
                throw invalid("stockCritico debe ser un número válido o estar vacío.");
            }
        }
        if (value instanceof String string && string.isBlank()) {
            return null;
        }
        throw invalid("stockCritico debe ser un número válido o estar vacío.");
    }

    private BigDecimal validarImporte(BigDecimal value, String field, boolean required) {
        if (value == null) {
            if (required) {
                throw invalid("El campo " + field + " es obligatorio.");
            }
            return null;
        }
        if (value.signum() < 0) {
            throw invalid("El campo " + field + " no puede ser negativo.");
        }

        BigDecimal normalized = value.stripTrailingZeros();
        int integerDigits = normalized.precision() - normalized.scale();
        if (normalized.scale() > 2 || integerDigits > 36) {
            throw invalid("El campo " + field + " debe caber en numeric(38,2).");
        }
        return value;
    }

    private String textoObligatorio(String value, String field) {
        if (value == null || value.isBlank()) {
            throw invalid("El campo " + field + " es obligatorio.");
        }
        return value;
    }

    private String textoNoNulo(String value, String field) {
        if (value == null) {
            throw invalid("El campo " + field + " no puede ser null.");
        }
        return value;
    }

    private ProductoInvalidoException invalid(String message) {
        return new ProductoInvalidoException(message);
    }
}
