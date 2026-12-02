package com.albedo.backend.initialization;

import com.albedo.backend.product.dto.ProductoCreateRequest;
import com.albedo.backend.product.entity.Producto;
import com.albedo.backend.product.mapper.ProductoMapper;
import com.albedo.backend.product.repository.ProductoRepository;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class ProductoSeedService {
    private static final String RESOURCE = "productos-iniciales.json";
    private static final BigDecimal STOCK_INICIAL = BigDecimal.TEN;

    private final ProductoRepository productos;
    private final ProductoMapper mapper;
    private final ObjectMapper objectMapper;

    public ProductoSeedService(ProductoRepository productos, ProductoMapper mapper, ObjectMapper objectMapper) {
        this.productos = productos;
        this.mapper = mapper;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public int cargarProductosFaltantes() {
        List<ProductoCreateRequest> seeds = leerProductos();
        Set<String> idsSeed = new HashSet<>();
        List<Producto> faltantes = new ArrayList<>();

        for (ProductoCreateRequest seed : seeds) {
            Producto producto = mapper.toEntity(seed);
            if (producto.getStock() == null) {
                producto.setStock(STOCK_INICIAL);
            }
            if (!idsSeed.add(producto.getIdPublico())) {
                throw new IllegalStateException("El catálogo inicial contiene IDs públicos duplicados.");
            }
            if (!productos.existsByIdPublico(producto.getIdPublico())) {
                faltantes.add(producto);
            }
        }

        productos.saveAllAndFlush(faltantes);
        List<Producto> sinStock = productos.findAllByStockIsNull();
        sinStock.forEach(producto -> producto.setStock(STOCK_INICIAL));
        productos.saveAllAndFlush(sinStock);
        return faltantes.size();
    }

    private List<ProductoCreateRequest> leerProductos() {
        try (InputStream input = new ClassPathResource(RESOURCE).getInputStream()) {
            return objectMapper.readValue(input, new TypeReference<>() { });
        } catch (IOException exception) {
            throw new IllegalStateException("No se pudo leer el catálogo inicial empaquetado.", exception);
        }
    }
}
