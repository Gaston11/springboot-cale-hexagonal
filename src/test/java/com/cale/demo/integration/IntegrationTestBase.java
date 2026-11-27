package com.cale.demo.integration;

import com.cale.demo.application.port.out.auth.PasswordEncoderPort;
import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.domain.Rol;
import com.cale.demo.domain.Usuario;
import com.cale.demo.infrastructure.adapter.in.web.dto.request.CategoriaRequestDto;
import com.cale.demo.infrastructure.adapter.in.web.dto.request.LoginRequest;
import com.cale.demo.infrastructure.adapter.in.web.dto.request.PostRequestDto;
import com.cale.demo.infrastructure.adapter.in.web.dto.request.RegisterRequest;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.LoginResponse;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.PostResponseDto;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Set;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public abstract class IntegrationTestBase {

    @Autowired
    protected UsuarioRepositoryPort usuarioRepositoryPort;

    @Autowired
    private PasswordEncoderPort passwordEncoderPort;

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected ObjectMapper objectMapper;

    protected void registrarUsuario(String email) throws Exception {

        RegisterRequest request = new RegisterRequest();
        request.setNombre("Gaston");
        request.setApellido("Perez");
        request.setEmail(email);
        request.setPassword("123456");

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    protected String obtenerToken(String email, String password) throws Exception {

        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setEmail(email);
        loginRequest.setPassword(password);

        MvcResult loginResult = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn();

        String json = loginResult.getResponse().getContentAsString();

        LoginResponse response = objectMapper.readValue(json, LoginResponse.class);

        return response.getToken();
    }

    protected Long crearCategoria(String token, String nombre) throws Exception {

        CategoriaRequestDto request = new CategoriaRequestDto();
        request.setNombre(nombre);

        MvcResult result = mockMvc.perform(post("/categoria")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn();

        String json = result.getResponse().getContentAsString();
        JsonNode response = objectMapper.readTree(json);
        return response.get("id").asLong();
    }

    // Requiere un token ADMIN porque crea previamente una categoría.
    protected Long crearPost(String token) throws Exception {
        Long categoriaId = crearCategoria(token, "Categoria de prueba");
        return crearPost(token, categoriaId);
    }

    protected Long crearPost(String token, Long categoriaId) throws Exception {

        PostRequestDto request = new PostRequestDto();
        request.setTitulo("Post 1");
        request.setDescripcion("Descripcion 1");
        request.setCategoriaIds(Set.of(categoriaId));

        MvcResult result = mockMvc.perform(post("/post")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn();

        PostResponseDto response = objectMapper.readValue(
                result.getResponse().getContentAsString(),
                PostResponseDto.class
        );

        return response.getId();
    }

    protected void crearUsuarioAdmin(String email) {

        Usuario admin = new Usuario(
                null,
                "Admin",
                email,
                10,
                "Test"
        );

        admin.setRol(Rol.ADMIN);
        admin.setPassword(passwordEncoderPort.encode("123456"));

        usuarioRepositoryPort.guardar(admin);
    }

    protected Long obtenerIdPorEmail(String email) {
        return usuarioRepositoryPort.obtenerUsuarioPorMail(email)
                .orElseThrow(() ->
                        new IllegalStateException("Usuario no encontrado: " + email))
                .getId();
    }
}