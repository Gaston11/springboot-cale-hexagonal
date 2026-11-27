
package com.cale.demo.integration;

import com.cale.demo.domain.Usuario;
import com.cale.demo.infrastructure.adapter.in.web.dto.request.PrioridadRequest;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class UsuarioIntegrationTest extends IntegrationTestBase {

    @Test
    void buscarUsuarios() throws Exception {

        crearUsuarioAdmin("admin@mail.com");
        String token = obtenerToken("admin@mail.com", "123456");

        mockMvc.perform(get("/usuario")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contenido").isArray());
    }

    @Test
    void buscarUsuarioPorPrioridad() throws Exception {

        crearUsuarioAdmin("admin@mail.com");
        String token = obtenerToken("admin@mail.com", "123456");

        mockMvc.perform(get("/usuario/query")
                        .param("prioridad", "10")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Admin"));
    }

    @Test
    void buscarUsuarioPorId() throws Exception {

        crearUsuarioAdmin("admin@mail.com");
        String token = obtenerToken("admin@mail.com", "123456");
        Long id = obtenerIdPorEmail("admin@mail.com");

        mockMvc.perform(get("/usuario/{id}", id)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.nombre").value("Admin"));
    }

    @Test
    void adminPuedeEliminarUsuario() throws Exception {

        crearUsuarioAdmin("admin@mail.com");
        registrarUsuario("usuario@mail.com");

        Long id = obtenerIdPorEmail("usuario@mail.com");
        String token = obtenerToken("admin@mail.com", "123456");

        mockMvc.perform(get("/usuario/{id}", id)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/usuario/{id}", id)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/usuario/{id}", id)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    @Test
    void usuarioConRolUserNoPuedeModificarPrioridad() throws Exception {

        registrarUsuario("usuario@mail.com");

        String token = obtenerToken("usuario@mail.com", "123456");
        Long id = obtenerIdPorEmail("usuario@mail.com");

        PrioridadRequest request = new PrioridadRequest();
        request.setPrioridad(1);

        mockMvc.perform(patch("/usuario/{id}/prioridad", id)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    void usuarioConRolAdminPuedeModificarPrioridad() throws Exception {

        crearUsuarioAdmin("admin@mail.com");
        registrarUsuario("usuario@mail.com");

        String token = obtenerToken("admin@mail.com", "123456");
        Long id = obtenerIdPorEmail("usuario@mail.com");

        PrioridadRequest request = new PrioridadRequest();
        request.setPrioridad(1);

        mockMvc.perform(get("/usuario/{id}", id)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        mockMvc.perform(patch("/usuario/{id}/prioridad", id)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/usuario/{id}", id)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        Usuario actualizado = usuarioRepositoryPort.obtenerUsuarioPorId(id);

        assertEquals(1, actualizado.getPrioridad());
    }

    @Test
    void buscarUsuarioPorIdInexistenteDevuelve404() throws Exception {

        crearUsuarioAdmin("admin@mail.com");
        String token = obtenerToken("admin@mail.com", "123456");

        mockMvc.perform(get("/usuario/{id}", 999999L)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    @Test
    void buscarUsuarioPorPrioridadInexistenteDevuelveListaVacia() throws Exception {

        crearUsuarioAdmin("admin@mail.com");
        String token = obtenerToken("admin@mail.com", "123456");

        mockMvc.perform(get("/usuario/query")
                        .param("prioridad", "999")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void usuarioNoPuedeEliminarUsuario() throws Exception {

        registrarUsuario("usuarioA@mail.com");
        registrarUsuario("usuarioB@mail.com");

        Long id = obtenerIdPorEmail("usuarioB@mail.com");
        String token = obtenerToken("usuarioA@mail.com", "123456");

        mockMvc.perform(get("/usuario/{id}", id)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/usuario/{id}", id)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/usuario/{id}", id)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }
}
