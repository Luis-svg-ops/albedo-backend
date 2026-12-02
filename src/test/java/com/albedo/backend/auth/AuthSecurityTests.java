package com.albedo.backend.auth;

import com.albedo.backend.IsolatedPostgresTest;
import com.albedo.backend.user.entity.RolUsuario;
import com.albedo.backend.user.entity.Usuario;
import com.albedo.backend.user.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AuthSecurityTests extends IsolatedPostgresTest {

    private static final String PASSWORD_FIXTURE = "Prueba-segura-123";

    @Autowired MockMvc mockMvc;
    @Autowired UsuarioRepository usuarios;
    @Autowired PasswordEncoder passwordEncoder;

    @Test
    void registroFuerzaRolClienteYGuardaHash() throws Exception {
        mockMvc.perform(post("/api/auth/registro").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registroJson("cliente@ejemplo.cl", "12.345.678-5", "Administrador")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tipoUsuario").value("Cliente"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist())
                .andExpect(jsonPath("$.contrasena").doesNotExist());

        Usuario guardado = usuarios.findByCorreoIgnoreCase("cliente@ejemplo.cl").orElseThrow();
        assertNotEquals(PASSWORD_FIXTURE, guardado.getPasswordHash());
        assertTrue(passwordEncoder.matches(PASSWORD_FIXTURE, guardado.getPasswordHash()));
        assertTrue(guardado.getRol() == RolUsuario.CLIENTE);
    }

    @Test
    void loginCreaSesionServidorYLogoutLaInvalida() throws Exception {
        registrar("sesion@ejemplo.cl", "12.345.678-5");
        MvcResult login = mockMvc.perform(post("/api/auth/login").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson("sesion@ejemplo.cl", PASSWORD_FIXTURE)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tipoUsuario").value("Cliente"))
                .andReturn();

        MockHttpSession session = (MockHttpSession) login.getRequest().getSession(false);
        assertNotNull(session);
        mockMvc.perform(get("/api/auth/me").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correo").value("sesion@ejemplo.cl"));
        mockMvc.perform(post("/api/auth/logout").session(session).with(csrf()))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/auth/me").session(session))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rechazaCredencialesIncorrectasYRegistroSinCsrf() throws Exception {
        registrar("auth@ejemplo.cl", "12.345.678-5");
        mockMvc.perform(post("/api/auth/login").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson("auth@ejemplo.cl", "incorrecta")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo").value("credenciales_invalidas"));

        mockMvc.perform(post("/api/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registroJson("sin-csrf@ejemplo.cl", "11.222.333-4", null)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "CLIENTE")
    void clienteLeeCatalogoPeroNoPuedeModificarProductos() throws Exception {
        mockMvc.perform(get("/api/productos")).andExpect(status().isOk());
        mockMvc.perform(post("/api/productos").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(productoJson()))
                .andExpect(status().isForbidden());
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch(
                                "/api/productos/ausente").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"nombre\":\"Cambio\"}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/productos/ausente").with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "VENDEDOR")
    void vendedorNoPuedeMutarProductos() throws Exception {
        mockMvc.perform(post("/api/productos").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(productoJson()))
                .andExpect(status().isForbidden());
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch(
                                "/api/productos/ausente").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"nombre\":\"Cambio\"}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/productos/ausente").with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void administradorPuedeCrearProductos() throws Exception {
        mockMvc.perform(post("/api/productos").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(productoJson()))
                .andExpect(status().isCreated());
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch(
                                "/api/productos/auth-producto").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"nombre\":\"Actualizado\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(delete("/api/productos/auth-producto").with(csrf()))
                .andExpect(status().isNoContent());
    }

    private void registrar(String correo, String run) throws Exception {
        mockMvc.perform(post("/api/auth/registro").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registroJson(correo, run, null)))
                .andExpect(status().isCreated());
    }

    private String registroJson(String correo, String run, String tipoUsuario) {
        String rol = tipoUsuario == null ? "" : ",\"tipoUsuario\":\"" + tipoUsuario + "\"";
        return """
                {"run":"%s","nombre":"Ana","apellidos":"Prueba","correo":"%s",
                 "contrasena":"%s"%s}
                """.formatted(run, correo, PASSWORD_FIXTURE, rol);
    }

    private String loginJson(String correo, String contrasena) {
        return "{\"correo\":\"%s\",\"contrasena\":\"%s\"}".formatted(correo, contrasena);
    }

    private String productoJson() {
        return """
                {"id":"auth-producto","nombre":"Producto","descripcion":"Prueba",
                 "precio":1000,"categoria":"Chaquetas","imagen":"producto.png",
                 "colores":[]}
                """;
    }
}
