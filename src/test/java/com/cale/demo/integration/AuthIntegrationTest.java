package com.cale.demo.integration;

import com.cale.demo.infrastructure.adapter.in.web.dto.request.LoginRequest;
import com.cale.demo.infrastructure.adapter.in.web.dto.request.RegisterRequest;
import jakarta.transaction.Transactional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;

import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class AuthIntegrationTest extends IntegrationTestBase{

    @Autowired
    private UsuarioRepositoryPort usuarioRepositoryPort;

    @Test
    void registerCreaUsuario() throws Exception {

        registrarUsuario("gaston@mail.com");

        assertTrue(
                usuarioRepositoryPort.obtenerUsuarioPorMail("gaston@mail.com").isPresent()
        );
    }

    @Test
    void registerCreaUsuarioYLuegoPuedoLoguear() throws Exception {

        registrarUsuario("gaston@mail.com");

        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setEmail("gaston@mail.com");
        loginRequest.setPassword("123456");

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token", startsWith("eyJ")));
    }

    @Test
    void noPermiteRegistrarEmailDuplicado() throws Exception {

        registrarUsuario("gaston@mail.com");

        RegisterRequest request = new RegisterRequest();
        request.setNombre("Gaston");
        request.setApellido("Perez");
        request.setEmail("gaston@mail.com");
        request.setPassword("123456");

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());

        assertTrue(
                usuarioRepositoryPort.obtenerUsuarioPorMail("gaston@mail.com").isPresent()
        );
    }

    @Test
    void loginConPasswordIncorrectaDevuelve401() throws Exception {

        registrarUsuario("gaston@mail.com");

        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setEmail("gaston@mail.com");
        loginRequest.setPassword("Error");

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void loginConEmailInexistenteDevuelve401() throws Exception {

        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setEmail("inexistente@mail.com");
        loginRequest.setPassword("123456");

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void registerConEmailInvalidoDevuelve400() throws Exception {

        RegisterRequest request = new RegisterRequest();
        request.setNombre("Gaston");
        request.setApellido("Perez");
        request.setEmail("email-invalido");
        request.setPassword("123456");

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        assertTrue(
                usuarioRepositoryPort.obtenerUsuarioPorMail("email-invalido").isEmpty()
        );
    }

}
