package com.albedo.backend.product.repository;

import com.albedo.backend.IsolatedPostgresTest;
import com.albedo.backend.product.entity.Categoria;
import com.albedo.backend.product.entity.Producto;
import com.albedo.backend.product.entity.ProductoColor;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ProductoRepositoryPersistenceTests extends IsolatedPostgresTest {

    @Autowired
    private ProductoRepository repository;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private CategoriaRepository categorias;

    @Test
    void creaYConsultaProductoPorIdentificadorPublico() {
        Producto producto = producto("chaqueta-prueba");
        producto.setStock(new BigDecimal("2.50"));
        producto.setStockCritico(new BigDecimal("0.25"));

        Producto guardado = repository.saveAndFlush(producto);
        assertNotNull(guardado.getId());

        entityManager.clear();
        Producto consultado = repository.findByIdPublico("chaqueta-prueba").orElseThrow();

        assertEquals("chaqueta-prueba", consultado.getIdPublico());
        assertEquals(new BigDecimal("2.50"), consultado.getStock());
        assertEquals(new BigDecimal("0.25"), consultado.getStockCritico());
    }

    @Test
    void actualizaProductoPersistido() {
        Producto producto = repository.saveAndFlush(producto("polar-prueba"));
        producto.setNombre("Polar actualizado");
        producto.setPrecio(new BigDecimal("34990.50"));
        repository.flush();

        entityManager.clear();
        Producto actualizado = repository.findByIdPublico("polar-prueba").orElseThrow();

        assertEquals("Polar actualizado", actualizado.getNombre());
        assertEquals(new BigDecimal("34990.50"), actualizado.getPrecio());
    }

    @Test
    void eliminaProductoPersistido() {
        Producto producto = repository.saveAndFlush(producto("pantalon-prueba"));
        Long idInterno = producto.getId();

        repository.deleteById(idInterno);
        repository.flush();

        assertFalse(repository.existsById(idInterno));
        assertTrue(repository.findByIdPublico("pantalon-prueba").isEmpty());
    }

    @Test
    void rechazaIdentificadoresPublicosDuplicados() {
        repository.saveAndFlush(producto("id-publico-unico"));

        assertThrows(DataIntegrityViolationException.class,
                () -> repository.saveAndFlush(producto("id-publico-unico")));
    }

    @Test
    void conservaYActualizaElOrdenDeColores() {
        Producto producto = producto("chaqueta-colores");
        producto.setColores(List.of(
                color("Amarillo", "#e3a91c", "img/amarillo.png"),
                color("Negro", "#17191b", "img/negro.png"),
                color("Oliva", "#596247", "img/oliva.png")
        ));
        repository.saveAndFlush(producto);

        entityManager.clear();
        Producto consultado = repository.findByIdPublico("chaqueta-colores").orElseThrow();
        assertEquals(List.of("Amarillo", "Negro", "Oliva"), nombresColores(consultado));

        List<ProductoColor> reordenados = List.of(
                consultado.getColores().get(2),
                consultado.getColores().get(0),
                consultado.getColores().get(1)
        );
        consultado.setColores(reordenados);
        repository.flush();

        entityManager.clear();
        Producto actualizado = repository.findByIdPublico("chaqueta-colores").orElseThrow();
        assertEquals(List.of("Oliva", "Amarillo", "Negro"), nombresColores(actualizado));
    }

    private Producto producto(String idPublico) {
        Categoria chaquetas = categorias.findByNombreIgnoreCase("Chaquetas")
                .orElseGet(() -> categorias.save(new Categoria("Chaquetas")));
        return new Producto(
                idPublico,
                "Producto de persistencia",
                "Descripción de prueba",
                new BigDecimal("14990.00"),
                chaquetas,
                "img/producto-prueba.png"
        );
    }

    private static ProductoColor color(String nombre, String valor, String imagen) {
        return new ProductoColor(nombre, valor, imagen);
    }

    private static List<String> nombresColores(Producto producto) {
        return producto.getColores().stream().map(ProductoColor::getNombre).toList();
    }
}
