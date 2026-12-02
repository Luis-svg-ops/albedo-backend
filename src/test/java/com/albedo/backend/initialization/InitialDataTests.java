package com.albedo.backend.initialization;

import com.albedo.backend.IsolatedPostgresTest;
import com.albedo.backend.product.entity.Producto;
import com.albedo.backend.product.repository.ProductoRepository;
import com.albedo.backend.user.entity.Rol;
import com.albedo.backend.user.entity.Usuario;
import com.albedo.backend.user.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest(properties = "albedo.init.products.enabled=true")
@Transactional
class InitialDataTests extends IsolatedPostgresTest {

    @Autowired ProductoRepository productos;
    @Autowired UsuarioRepository usuarios;
    @Autowired ProductoSeedService productoSeedService;
    @Autowired AdminBootstrapService adminBootstrapService;
    @Autowired PasswordEncoder passwordEncoder;
    @Autowired Environment environment;
    @Autowired com.albedo.backend.product.service.CategoriaService categoriaService;

    @Test
    void importaLos15ProductosRealesConSusAtributosYColoresOrdenados() {
        assertEquals(15, productos.count());

        Producto chaqueta = productos.findByIdPublico("chaqueta-cordillera").orElseThrow();
        assertEquals("Chaqueta Cordillera", chaqueta.getNombre());
        assertEquals("Chaquetas", chaqueta.getCategoria().getNombre());
        assertEquals(0, new BigDecimal("59990").compareTo(chaqueta.getPrecio()));
        assertEquals(0, new BigDecimal("10").compareTo(chaqueta.getStock()));
        assertEquals("img/chaqueta-cordillera.png", chaqueta.getImagen());
        assertEquals(5, chaqueta.getColores().size());
        assertEquals("Amarillo", chaqueta.getColores().get(0).getNombre());
        assertEquals("Negro", chaqueta.getColores().get(1).getNombre());
    }

    @Test
    void unaSegundaCargaNoDuplicaProductosNiColores() {
        assertEquals(0, productoSeedService.cargarProductosFaltantes());
        assertEquals(15, productos.count());
        assertEquals(5, productos.findByIdPublico("chaqueta-cordillera").orElseThrow()
                .getColores().size());
    }

    @Test
    void conservaProductosExistentesAunqueDifieranDelCatalogoInicial() {
        Producto existente = productos.findByIdPublico("chaqueta-cordillera").orElseThrow();
        existente.setNombre("Nombre administrado");
        existente.setPrecio(new BigDecimal("77777.00"));
        productos.saveAndFlush(existente);

        assertEquals(0, productoSeedService.cargarProductosFaltantes());
        Producto conservado = productos.findByIdPublico("chaqueta-cordillera").orElseThrow();
        assertEquals("Nombre administrado", conservado.getNombre());
        assertEquals(new BigDecimal("77777.00"), conservado.getPrecio());
        assertEquals(15, productos.count());
    }

    @Test
    void inicializaSoloElStockNoDefinidoSinSobrescribirExistencias() {
        Producto sinStock = productos.findByIdPublico("chaqueta-cordillera").orElseThrow();
        sinStock.setStock(null);
        Producto conStock = productos.findByIdPublico("chaqueta-andes").orElseThrow();
        conStock.setStock(new BigDecimal("4"));
        productos.saveAndFlush(sinStock);
        productos.saveAndFlush(conStock);

        Producto fueraDelCatalogoBase = productos.saveAndFlush(new Producto(
                "producto-administrado", "Producto administrado", "Descripción de prueba",
                new BigDecimal("1000"), categoriaService.obtenerOCrear("Chaquetas"), "img/producto.png"));
        assertNull(fueraDelCatalogoBase.getStock());

        assertEquals(0, productoSeedService.cargarProductosFaltantes());
        assertEquals(0, new BigDecimal("10").compareTo(
                productos.findByIdPublico("chaqueta-cordillera").orElseThrow().getStock()));
        assertEquals(0, new BigDecimal("4").compareTo(
                productos.findByIdPublico("chaqueta-andes").orElseThrow().getStock()));
        assertEquals(0, new BigDecimal("10").compareTo(
                productos.findByIdPublico("producto-administrado").orElseThrow().getStock()));

        productoSeedService.cargarProductosFaltantes();
        assertEquals(0, new BigDecimal("4").compareTo(
                productos.findByIdPublico("chaqueta-andes").orElseThrow().getStock()));
    }

    @Test
    void adminInicialEsExplicitoYGuardaSoloElHash() {
        assertFalse(environment.getProperty("albedo.init.admin.enabled", Boolean.class, false));
        String password = UUID.randomUUID() + "Aa9!";

        assertTrue(adminBootstrapService.crearSiNoExiste(
                "bootstrap-admin@albedo.test", "12.345.678-5", "Admin", "Inicial", password));
        Usuario admin = usuarios.findByCorreoIgnoreCase("bootstrap-admin@albedo.test").orElseThrow();
        assertTrue(admin.tieneRol(Rol.ADMIN));
        assertNotEquals(password, admin.getPasswordHash());
        assertTrue(passwordEncoder.matches(password, admin.getPasswordHash()));
    }

    @Test
    void bootstrapNoPromueveNiSobrescribeUnaCuentaExistente() {
        String passwordHash = passwordEncoder.encode(UUID.randomUUID().toString());
        Usuario cliente = usuarios.saveAndFlush(new Usuario(
                "11.222.333-9", "Cliente", "Existente", "existente@albedo.test", passwordHash));

        assertFalse(adminBootstrapService.crearSiNoExiste(
                "EXISTENTE@ALBEDO.TEST", "99.999.999-9", "Otro", "Nombre", "password-nueva"));

        Usuario conservado = usuarios.findById(cliente.getId()).orElseThrow();
        assertFalse(conservado.tieneRol(Rol.ADMIN));
        assertEquals("Cliente", conservado.getNombre());
        assertEquals(passwordHash, conservado.getPasswordHash());
    }

    @Test
    void bootstrapFallaSinCredencialesCompletasYSinTocarUsuarios() {
        assertThrows(IllegalStateException.class,
                () -> adminBootstrapService.crearSiNoExiste("", "", "", "", ""));
        assertEquals(0, usuarios.count());
    }
}
