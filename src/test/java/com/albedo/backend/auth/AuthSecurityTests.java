package com.albedo.backend.auth;

import com.albedo.backend.IsolatedPostgresTest;
import com.albedo.backend.user.entity.Rol;
import com.albedo.backend.user.entity.Usuario;
import com.albedo.backend.user.repository.RolRepository;
import com.albedo.backend.user.repository.UsuarioRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.startsWith;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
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
class AuthSecurityTests extends IsolatedPostgresTest {

    private static final String PASSWORD_FIXTURE = "Prueba-segura-123";

    @Autowired MockMvc mockMvc;
    @Autowired UsuarioRepository usuarios;
    @Autowired RolRepository roles;
    @Autowired PasswordEncoder passwordEncoder;

    @Test
    void registroDevuelveTokenFuerzaRolClienteYGuardaHashBCrypt() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registroJson("cliente@ejemplo.cl", "12.345.678-5", "Administrador")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").value(startsWith("eyJ")))
                .andExpect(jsonPath("$.tipoUsuario").value("Cliente"))
                .andExpect(jsonPath("$.roles[0]").value(Rol.CLIENTE))
                .andExpect(jsonPath("$.passwordHash").doesNotExist())
                .andExpect(jsonPath("$.contrasena").doesNotExist());

        Usuario guardado = usuarios.findByCorreoIgnoreCase("cliente@ejemplo.cl").orElseThrow();
        assertNotEquals(PASSWORD_FIXTURE, guardado.getPasswordHash());
        assertTrue(guardado.getPasswordHash().startsWith("$2a$"), "La contraseña debe quedar en BCrypt");
        assertTrue(passwordEncoder.matches(PASSWORD_FIXTURE, guardado.getPasswordHash()));
        assertTrue(guardado.tieneRol(Rol.CLIENTE));
        assertEquals(1, guardado.getRoles().size());
    }

    @Test
    void loginDevuelveTokenQueAutenticaPeticionesSinSesion() throws Exception {
        registrar("token@ejemplo.cl", "12.345.678-5");
        String token = login("token@ejemplo.cl");

        mockMvc.perform(get("/api/v1/auth/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correo").value("token@ejemplo.cl"));
        mockMvc.perform(get("/api/v1/auth/me"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson("token@ejemplo.cl", PASSWORD_FIXTURE)))
                .andExpect(header().doesNotExist("Set-Cookie"));
    }

    @Test
    void rechazaCredencialesIncorrectasYTokensAlterados() throws Exception {
        registrar("auth@ejemplo.cl", "12.345.678-5");
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson("auth@ejemplo.cl", "incorrecta-123")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo").value("credenciales_invalidas"));

        String alterado = login("auth@ejemplo.cl") + "x";
        mockMvc.perform(get("/api/v1/auth/me").header("Authorization", "Bearer " + alterado))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void tokenDeClienteLeeCatalogoPeroNoPuedeModificarProductos() throws Exception {
        registrar("comprador@ejemplo.cl", "12.345.678-5");
        String bearer = "Bearer " + login("comprador@ejemplo.cl");

        mockMvc.perform(get("/api/v1/productos")).andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/productos").header("Authorization", bearer)
                        .contentType(MediaType.APPLICATION_JSON).content(productoJson()))
                .andExpect(status().isForbidden());
        mockMvc.perform(patch("/api/v1/productos/ausente").header("Authorization", bearer)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"nombre\":\"Cambio\"}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/v1/productos/ausente").header("Authorization", bearer))
                .andExpect(status().isForbidden());
    }

    @Test
    void sinTokenNoSePuedeModificarProductos() throws Exception {
        mockMvc.perform(post("/api/v1/productos")
                        .contentType(MediaType.APPLICATION_JSON).content(productoJson()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "VENDEDOR")
    void vendedorNoPuedeMutarProductos() throws Exception {
        mockMvc.perform(post("/api/v1/productos")
                        .contentType(MediaType.APPLICATION_JSON).content(productoJson()))
                .andExpect(status().isForbidden());
        mockMvc.perform(patch("/api/v1/productos/ausente")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"nombre\":\"Cambio\"}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/v1/productos/ausente"))
                .andExpect(status().isForbidden());
    }

    @Test
    void tokenDeAdministradorPuedeCrearActualizarYEliminarProductos() throws Exception {
        Usuario admin = new Usuario("11.111.111-1", "Admin", "Prueba", "admin@ejemplo.cl",
                passwordEncoder.encode(PASSWORD_FIXTURE));
        admin.getRoles().add(roles.findByNombre(Rol.ADMIN).orElseThrow());
        usuarios.saveAndFlush(admin);
        String bearer = "Bearer " + login("admin@ejemplo.cl");

        mockMvc.perform(post("/api/v1/productos").header("Authorization", bearer)
                        .contentType(MediaType.APPLICATION_JSON).content(productoJson()))
                .andExpect(status().isCreated());
        mockMvc.perform(patch("/api/v1/productos/auth-producto").header("Authorization", bearer)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"nombre\":\"Actualizado\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(delete("/api/v1/productos/auth-producto").header("Authorization", bearer))
                .andExpect(status().isNoContent());
    }

    private void registrar(String correo, String run) throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registroJson(correo, run, null)))
                .andExpect(status().isCreated());
    }

    private String login(String correo) throws Exception {
        String body = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson(correo, PASSWORD_FIXTURE)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.token");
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
