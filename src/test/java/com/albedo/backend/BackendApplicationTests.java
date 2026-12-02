package com.albedo.backend;

import com.albedo.backend.product.repository.ProductoRepository;
import com.albedo.backend.user.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

@SpringBootTest
class BackendApplicationTests extends IsolatedPostgresTest {

	@Autowired ProductoRepository productos;
	@Autowired UsuarioRepository usuarios;
	@Autowired Environment environment;

	@Test
	void contextLoads() {
	}

	@Test
	void mantieneDesactivadasLasCargasInicialesPorDefecto() {
		assertFalse(environment.getProperty("albedo.init.products.enabled", Boolean.class, false));
		assertFalse(environment.getProperty("albedo.init.admin.enabled", Boolean.class, false));
		assertEquals(0, productos.count());
		assertEquals(0, usuarios.count());
	}

}
