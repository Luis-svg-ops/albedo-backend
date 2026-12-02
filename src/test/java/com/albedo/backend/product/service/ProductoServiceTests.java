package com.albedo.backend.product.service;

import com.albedo.backend.IsolatedPostgresTest;
import com.albedo.backend.product.dto.ProductoColorDto;
import com.albedo.backend.product.dto.ProductoCreateRequest;
import com.albedo.backend.product.dto.ProductoPatchRequest;
import com.albedo.backend.product.dto.ProductoResponse;
import com.albedo.backend.product.exception.ProductoDuplicadoException;
import com.albedo.backend.product.exception.ProductoInvalidoException;
import com.albedo.backend.product.exception.ProductoNoEncontradoException;
import com.albedo.backend.product.mapper.ProductoMapper;
import com.albedo.backend.product.repository.ProductoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({ProductoService.class, ProductoMapper.class})
class ProductoServiceTests extends IsolatedPostgresTest {

    @Autowired
    private ProductoService service;

    @Autowired
    private ProductoRepository repository;

    @Test
    void creaListaYConsultaConIdPublicoDeReact() {
        ProductoResponse creado = service.crear(request("chaqueta-api"));

        assertEquals("chaqueta-api", creado.id());
        assertTrue(repository.existsByIdPublico("chaqueta-api"));
        assertEquals("chaqueta-api", service.obtener("chaqueta-api").id());
        assertEquals(1, service.listar().size());
    }

    @Test
    void respuestaUsaElIdPublicoYOmiteLaPkInternaYOpcionalesNulos() throws Exception {
        ProductoResponse producto = service.crear(request("producto-json"));
        String json = new ObjectMapper().writeValueAsString(producto);

        assertTrue(json.contains("\"id\":\"producto-json\""));
        assertFalse(json.contains("\"idPublico\""));
        assertFalse(json.contains("\"codigo\""));
        assertFalse(json.contains("\"stockCritico\""));
    }

    @Test
    void actualizaSoloCamposPresentesYPermiteLimpiarOpcionales() {
        ProductoCreateRequest request = request("polar-parcial");
        request.setCodigo("SKU-1");
        request.setStock(new BigDecimal("3.50"));
        request.setStockCritico(new BigDecimal("0.75"));
        request.setOferta(true);
        ProductoResponse creado = service.crear(request);

        ProductoPatchRequest patch = new ProductoPatchRequest();
        patch.setDescripcion("Descripción actualizada");
        patch.setStock(null);
        patch.setStockCritico("");
        patch.setCodigo(null);
        ProductoResponse actualizado = service.actualizarParcial(creado.id(), patch);

        assertEquals("Descripción actualizada", actualizado.descripcion());
        assertEquals(creado.precio(), actualizado.precio());
        assertEquals(creado.colores(), actualizado.colores());
        assertEquals(true, actualizado.oferta());
        assertNull(actualizado.codigo());
        assertNull(actualizado.stock());
        assertNull(actualizado.stockCritico());
    }

    @Test
    void elJsonPatchDistingueOmitidoDeNullExplicitoYDeCadenaVacia() throws Exception {
        ProductoCreateRequest request = request("patch-json");
        request.setStock(new BigDecimal("4.25"));
        request.setStockCritico(new BigDecimal("1.50"));
        service.crear(request);

        ObjectMapper objectMapper = new ObjectMapper();
        ProductoPatchRequest omitido = objectMapper.readValue("{}", ProductoPatchRequest.class);
        assertFalse(omitido.stockPresente());
        assertFalse(omitido.stockCriticoPresente());

        ProductoPatchRequest explicito = objectMapper.readValue(
                "{\"stock\":null,\"stockCritico\":\"\"}", ProductoPatchRequest.class);
        assertTrue(explicito.stockPresente());
        assertTrue(explicito.stockCriticoPresente());
        ProductoResponse actualizado = service.actualizarParcial("patch-json", explicito);

        assertNull(actualizado.stock());
        assertNull(actualizado.stockCritico());

        ProductoPatchRequest numerico = objectMapper.readValue(
                "{\"stockCritico\":0.50}", ProductoPatchRequest.class);
        ProductoResponse conStockCritico = service.actualizarParcial("patch-json", numerico);
        assertEquals(0, new BigDecimal("0.50").compareTo(conStockCritico.stockCritico()));
    }

    @Test
    void rechazaNullExplicitoEnCampoObligatorioSinMutarElProducto() {
        ProductoResponse creado = service.crear(request("polar-nulo"));
        ProductoPatchRequest patch = new ProductoPatchRequest();
        patch.setPrecio(null);

        assertThrows(ProductoInvalidoException.class,
                () -> service.actualizarParcial(creado.id(), patch));
        assertEquals(creado.precio(), service.obtener(creado.id()).precio());
    }

    @Test
    void conservaElOrdenDeColoresAlCrearYActualizar() {
        ProductoCreateRequest request = request("chaqueta-orden");
        ProductoColorDto amarillo = new ProductoColorDto("Amarillo", "#e3a91c", "img/a.png");
        ProductoColorDto negro = new ProductoColorDto("Negro", "#17191b", "img/n.png");
        ProductoColorDto oliva = new ProductoColorDto("Oliva", "#596247", "img/o.png");
        request.setColores(List.of(amarillo, negro, oliva));
        service.crear(request);

        assertEquals(List.of("Amarillo", "Negro", "Oliva"),
                service.obtener("chaqueta-orden").colores().stream()
                        .map(ProductoColorDto::nombre).toList());

        ProductoPatchRequest patch = new ProductoPatchRequest();
        patch.setColores(List.of(oliva, amarillo, negro));
        assertEquals(List.of("Oliva", "Amarillo", "Negro"),
                service.actualizarParcial("chaqueta-orden", patch).colores().stream()
                        .map(ProductoColorDto::nombre).toList());
    }

    @Test
    void limpiaColoresConListaVaciaPeroRechazaNull() {
        service.crear(request("polar-colores"));

        ProductoPatchRequest nullPatch = new ProductoPatchRequest();
        nullPatch.setColores(null);
        assertThrows(ProductoInvalidoException.class,
                () -> service.actualizarParcial("polar-colores", nullPatch));

        ProductoPatchRequest emptyPatch = new ProductoPatchRequest();
        emptyPatch.setColores(List.of());
        assertTrue(service.actualizarParcial("polar-colores", emptyPatch).colores().isEmpty());
    }

    @Test
    void validaIdentificadoresPreciosStocksYStockCriticoVacio() {
        ProductoCreateRequest blankId = request(" ");
        assertThrows(ProductoInvalidoException.class, () -> service.crear(blankId));

        ProductoCreateRequest negativePrice = request("precio-negativo");
        negativePrice.setPrecio(new BigDecimal("-0.01"));
        assertThrows(ProductoInvalidoException.class, () -> service.crear(negativePrice));

        ProductoCreateRequest negativeStock = request("stock-negativo");
        negativeStock.setStock(new BigDecimal("-1"));
        assertThrows(ProductoInvalidoException.class, () -> service.crear(negativeStock));

        ProductoCreateRequest decimalStock = request("stock-decimal");
        decimalStock.setStock(new BigDecimal("1.25"));
        decimalStock.setStockCritico("");
        ProductoResponse created = service.crear(decimalStock);
        assertEquals(new BigDecimal("1.25"), created.stock());
        assertNull(created.stockCritico());
    }

    @Test
    void rechazaIdPublicoDuplicadoYGestionaProductoInexistente() {
        service.crear(request("id-duplicado"));
        assertThrows(ProductoDuplicadoException.class,
                () -> service.crear(request("id-duplicado")));
        assertThrows(ProductoNoEncontradoException.class,
                () -> service.obtener("no-existe"));
        assertThrows(ProductoNoEncontradoException.class,
                () -> service.eliminar("no-existe"));
    }

    @Test
    void eliminaPorIdPublico() {
        service.crear(request("producto-eliminar"));

        service.eliminar("producto-eliminar");

        assertFalse(repository.existsByIdPublico("producto-eliminar"));
    }

    private static ProductoCreateRequest request(String id) {
        ProductoCreateRequest request = new ProductoCreateRequest();
        request.setId(id);
        request.setNombre("Producto de prueba");
        request.setDescripcion("Descripción de prueba");
        request.setPrecio(new BigDecimal("14990.00"));
        request.setCategoria("Chaquetas");
        request.setImagen("img/producto-prueba.png");
        request.setColores(List.of(new ProductoColorDto("Negro", "#17191b", "img/negro.png")));
        return request;
    }
}
