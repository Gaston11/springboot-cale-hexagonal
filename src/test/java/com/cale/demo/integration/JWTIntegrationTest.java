package com.cale.demo.integration;

import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.domain.Usuario;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class JWTIntegrationTest extends IntegrationTestBase {

    @Autowired
    private UsuarioRepositoryPort usuarioRepositoryPort;

    @Test
    void crearPostSinAutorizacionDevuelve403() throws Exception {

        mockMvc.perform(post("/post")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    void crearPostConTokenFalsoDevuelve401() throws Exception {

        mockMvc.perform(post("/post")
                        .header("Authorization", "Bearer tokenFalso")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void tokenValidoPeroUsuarioNoExisteDevuelve401() throws Exception {

        registrarUsuario("gaston@mail.com");

        String token = obtenerToken("gaston@mail.com", "123456");

        Usuario usuario = usuarioRepositoryPort
                .obtenerUsuarioPorMail("gaston@mail.com")
                .orElseThrow();

        usuarioRepositoryPort.eliminarUsuario(usuario.getId());

        mockMvc.perform(get("/post")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void autorizacionConEsquemaIncorrectoDevuelve403() throws Exception {

        mockMvc.perform(get("/post")
                        .header("Authorization", "Basic abc123"))
                .andExpect(status().isForbidden());
    }

}
