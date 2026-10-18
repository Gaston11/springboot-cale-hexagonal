package com.cale.demo.integrationTest;

import com.cale.demo.domain.Usuario;
import com.cale.demo.exepciones.OperacionInvalidaException;
import com.cale.demo.infrastructure.adapter.in.web.dto.request.LoginRequest;
import com.cale.demo.infrastructure.adapter.in.web.dto.request.PostRequestDto;
import com.cale.demo.infrastructure.adapter.in.web.dto.request.RegisterRequest;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.LoginResponse;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.PostResponseDto;
import com.cale.demo.domain.Categoria;
import com.cale.demo.domain.Rol;
import com.cale.demo.repositories.UsuarioRepository;
import com.cale.demo.security.JwtService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Set;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public abstract class IntegrationTestBase {
    /*
    @Autowired
    public MockMvc mockMvc;

    @Autowired
    public ObjectMapper objectMapper;
    private JwtService jwtService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    public String registrarYLoguear(String email) throws Exception {
        this.registrarUsuario(email);
        return this.obtenerToken(email,"123456");
    }

    public Long crearPost(String token) throws Exception {
        PostRequestDto postRequestDto = new PostRequestDto();
        postRequestDto.setTitulo("Post 1");
        postRequestDto.setDescripcion("Descripcion 1");
        postRequestDto.setCategoriaIds(Set.of(crearCategoria("Java")));


        MvcResult postResult = mockMvc.perform(post("/post")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(postRequestDto)))
                .andExpect(status().isCreated())
                .andReturn();

        String json = postResult.getResponse().getContentAsString();
        PostResponseDto postResponseDto = objectMapper.readValue(json, PostResponseDto.class);
        return postResponseDto.getId();

    }

    public Long crearCategoria(String nombre) throws Exception {
        String mailAdmin = "adminCategoria@mail.com";
        if (this.usuarioRepository.findByEmail(mailAdmin).isEmpty()) {
            crearUsuarioAdmin(mailAdmin);
        }
        String token = obtenerToken(mailAdmin,"123456");

        Categoria categoria = new Categoria();
        categoria.setNombre(nombre);

        MvcResult categoriaResult = mockMvc.perform(post("/categoria")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(categoria)))
                .andExpect(status().isCreated())
                .andReturn();

        String json = categoriaResult.getResponse().getContentAsString();
        Categoria categoriaResponse = objectMapper.readValue(json, Categoria.class);
        return categoriaResponse.getId();
    }

    public void registrarUsuario(String email) throws Exception {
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

    public String obtenerToken(String email, String password) throws Exception {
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

    public Long crearUsuarioAdmin(String email) throws Exception {
        this.registrarUsuario(email);

        Usuario admin = usuarioRepository
                .findByEmail(email)
                .orElseThrow();

        admin.setRol(Rol.ADMIN);
        usuarioRepository.save(admin);
        return admin.getId();
    }

    public Long obtenerIdPorEmail(String email) throws Exception {
        Usuario usuario = usuarioRepository.findByEmail(email).orElseThrow(
                () -> new UsernameNotFoundException("Usuario no encontrado"));
        return usuario.getId();
    }

    public void validarUsuarioAdmin(String token) throws Exception {
        String subToken = token.substring(7);
        String email = jwtService.extraerEmail(subToken);

        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UsernameNotFoundException("Usuario no encontrado"));

        if (usuario.getRol() != Rol.ADMIN) {
            throw new OperacionInvalidaException("Usuario no puede crear categoria");
        }
    }


     */
}
