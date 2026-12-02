package com.albedo.backend.product.controller;

import com.albedo.backend.IsolatedPostgresTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.test.context.support.WithAnonymousUser;
import tools.jackson.databind.ObjectMapper;

import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@WithMockUser(roles = "ADMINISTRADOR")
class ProductoControllerTests extends IsolatedPostgresTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void exponeCrudConIdPublicoYStatusEsperados() throws Exception {
        String id = "api-producto-controller";
        String request = productoJson(id);

        mockMvc.perform(post("/api/productos")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/productos/" + id)))
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.idPublico").doesNotExist())
                .andExpect(jsonPath("$.stockCritico").doesNotExist());

        mockMvc.perform(get("/api/productos/{id}", id).accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.colores[0].nombre").value("Negro"));

        mockMvc.perform(get("/api/productos").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", hasItem(id)));

        mockMvc.perform(patch("/api/productos/{id}", id)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Nombre actualizado\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Nombre actualizado"))
                .andExpect(jsonPath("$.precio").value(12500.50));

        mockMvc.perform(delete("/api/productos/{id}", id).with(csrf()))
                .andExpect(status().isNoContent())
                .andExpect(content -> org.junit.jupiter.api.Assertions.assertEquals(
                        0, content.getResponse().getContentAsByteArray().length));
    }

    @Test
    void traduceValidacionesDuplicadosYRecursosInexistentes() throws Exception {
        String id = "api-producto-duplicado";
        String request = productoJson(id);
        mockMvc.perform(post("/api/productos").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(request))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/productos").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(request))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("producto_duplicado"));

        mockMvc.perform(post("/api/productos").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(productoJson("api-precio-invalido", "-1")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("producto_invalido"));

        mockMvc.perform(post("/api/productos").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("cuerpo_invalido"));

        mockMvc.perform(get("/api/productos/{id}", "producto-no-existe"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("producto_no_encontrado"));

        mockMvc.perform(delete("/api/productos/{id}", "producto-no-existe").with(csrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithAnonymousUser
    void permiteLecturaPublicaDelCatalogo() throws Exception {
        mockMvc.perform(get("/api/productos").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    void exigeCsrfEnSolicitudesQueModificanDatos() throws Exception {
        mockMvc.perform(post("/api/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(productoJson("api-csrf")))
                .andExpect(status().isForbidden());
    }

    private String productoJson(String id) throws Exception {
        return productoJson(id, "12500.50");
    }

    private String productoJson(String id, String precio) throws Exception {
        return """
                {
                  "id": "%s",
                  "nombre": "Producto API",
                  "descripcion": "Descripción de prueba",
                  "precio": %s,
                  "categoria": "Chaquetas",
                  "imagen": "img/producto-api.png",
                  "colores": [{"nombre": "Negro", "color": "#17191b", "imagen": "img/negro.png"}],
                  "stockCritico": ""
                }
                """.formatted(id, precio);
    }
}
