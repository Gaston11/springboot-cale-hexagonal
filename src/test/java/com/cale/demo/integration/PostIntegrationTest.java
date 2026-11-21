package com.cale.demo.integration;

import com.cale.demo.application.port.out.post.PostRepositoryPort;
import com.cale.demo.domain.Post;
import com.cale.demo.infrastructure.adapter.in.web.dto.request.ComentarioRequestDto;
import com.cale.demo.infrastructure.adapter.in.web.dto.request.PostRequestDto;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.ComentarioResponseDto;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class PostIntegrationTest extends IntegrationTestBase {

    @Autowired
    private PostRepositoryPort postRepositoryPort;

    @Test
    void crearPostYComprobarQueExista() throws Exception {

        crearUsuarioAdmin("admin@mail.com");
        String token = obtenerToken("admin@mail.com", "123456");

        Long postId = crearPost(token);

        mockMvc.perform(get("/post/{id}", postId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Post 1"))
                .andExpect(jsonPath("$.descripcion").value("Descripcion 1"));

        Post post = postRepositoryPort.findPostById(postId);

        assertEquals("Post 1", post.getTitulo());
        assertEquals("Descripcion 1", post.getDescripcion());
    }

    @Test
    void eliminarPostLoBorraDeLaBase() throws Exception {

        crearUsuarioAdmin("admin@mail.com");
        String token = obtenerToken("admin@mail.com", "123456");

        Long postId = crearPost(token);

        // Comprobamos que el post existe antes de eliminarlo.
        mockMvc.perform(get("/post/{id}", postId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        // Eliminamos el post.
        mockMvc.perform(delete("/post/{id}", postId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        // Comprobamos que ya no existe.
        mockMvc.perform(get("/post/{id}", postId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    @Test
    void actualizarPostPersistiendoCambios() throws Exception {

        crearUsuarioAdmin("admin@mail.com");
        String token = obtenerToken("admin@mail.com", "123456");

        Long postId = crearPost(token);

        // Comprobamos los datos originales.
        mockMvc.perform(get("/post/{id}", postId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Post 1"))
                .andExpect(jsonPath("$.descripcion").value("Descripcion 1"));

        // Preparamos los datos para actualizar.
        PostRequestDto postRequestDto = new PostRequestDto();
        postRequestDto.setTitulo("Java editado");
        postRequestDto.setDescripcion("Spring Boot editado");

        Long categoriaId = crearCategoria(token, "java");
        postRequestDto.setCategoriaIds(Set.of(categoriaId));

        // Actualizamos el post.
        mockMvc.perform(put("/post/{id}", postId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(postRequestDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Java editado"))
                .andExpect(jsonPath("$.descripcion").value("Spring Boot editado"));

        // Comprobamos que los cambios quedaron persistidos.
        Post actualizado = postRepositoryPort.findPostById(postId);

        assertEquals("Java editado", actualizado.getTitulo());
        assertEquals("Spring Boot editado", actualizado.getDescripcion());
    }

    @Test
    void obtenerPostDevuelveLosPersistidos() throws Exception {

        crearUsuarioAdmin("admin@mail.com");
        String token = obtenerToken("admin@mail.com", "123456");

        Long postId = crearPost(token);

        mockMvc.perform(get("/post/{id}", postId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Post 1"));
    }

    @Test
    void agregarComentarioAPostYComprobarQueExista() throws Exception {

        crearUsuarioAdmin("admin@mail.com");
        String token = obtenerToken("admin@mail.com", "123456");

        Long postId = crearPost(token);

        ComentarioRequestDto comentarioRequestDto = new ComentarioRequestDto();
        comentarioRequestDto.setComentario("Comentario 1");

        mockMvc.perform(post("/post/{id}/comentarios", postId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(comentarioRequestDto)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/post/{id}/comentarios", postId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].comentario").value("Comentario 1"))
                .andExpect(jsonPath("$[0].id").exists());
    }

    @Test
    void eliminarComentario() throws Exception {

        crearUsuarioAdmin("admin@mail.com");
        String token = obtenerToken("admin@mail.com", "123456");
        Long postId = crearPost(token);

        ComentarioRequestDto request = new ComentarioRequestDto();
        request.setComentario("Comentario 1");

        MvcResult result = mockMvc.perform(post("/post/{id}/comentarios", postId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn();

        ComentarioResponseDto comentario = objectMapper.readValue(
                result.getResponse().getContentAsString(),
                ComentarioResponseDto.class
        );

        mockMvc.perform(delete("/comentarios/{id}", comentario.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/post/{id}/comentarios", postId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void agregarVariosComentarioAPostYComprobarCantidadDeComentarios() throws Exception {

        crearUsuarioAdmin("admin@mail.com");
        String token = obtenerToken("admin@mail.com", "123456");
        Long postId = crearPost(token);

        ComentarioRequestDto primero = new ComentarioRequestDto();
        primero.setComentario("Comentario 1");

        ComentarioRequestDto segundo = new ComentarioRequestDto();
        segundo.setComentario("Comentario 2");

        mockMvc.perform(post("/post/{id}/comentarios", postId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(primero)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/post/{id}/comentarios", postId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(segundo)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/post/{id}/comentarios", postId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void usuarioNoPuedeEditarPostAjeno() throws Exception {

        crearUsuarioAdmin("admin@mail.com");
        String tokenAdmin = obtenerToken("admin@mail.com", "123456");

        Long categoriaId = crearCategoria(tokenAdmin, "Java");

        registrarUsuario("usuarioA@mail.com");
        String tokenA = obtenerToken("usuarioA@mail.com", "123456");

        registrarUsuario("usuarioB@mail.com");
        String tokenB = obtenerToken("usuarioB@mail.com", "123456");

        Long postId = crearPost(tokenA, categoriaId);

        PostRequestDto request = new PostRequestDto();
        request.setTitulo("Java editado");
        request.setDescripcion("Spring Boot editado");
        request.setCategoriaIds(Set.of(categoriaId));

        mockMvc.perform(put("/post/{id}", postId)
                        .header("Authorization", "Bearer " + tokenB)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminPuedeEditarPostAjeno() throws Exception {

        crearUsuarioAdmin("admin@mail.com");
        String tokenAdmin = obtenerToken("admin@mail.com", "123456");

        Long categoriaId = crearCategoria(tokenAdmin, "Java");

        registrarUsuario("usuarioA@mail.com");
        String tokenA = obtenerToken("usuarioA@mail.com", "123456");

        Long postId = crearPost(tokenA, categoriaId);

        PostRequestDto request = new PostRequestDto();
        request.setTitulo("Java editado por admin");
        request.setDescripcion("Spring Boot editado por admin");
        request.setCategoriaIds(Set.of(categoriaId));

        mockMvc.perform(put("/post/{id}", postId)
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Java editado por admin"))
                .andExpect(jsonPath("$.descripcion").value("Spring Boot editado por admin"));

        Post actualizado = postRepositoryPort.findPostById(postId);

        assertEquals("Java editado por admin", actualizado.getTitulo());
        assertEquals("Spring Boot editado por admin", actualizado.getDescripcion());
    }

    @Test
    void adminPuedeEliminarPostAjeno() throws Exception {

        crearUsuarioAdmin("admin@mail.com");
        String tokenAdmin = obtenerToken("admin@mail.com", "123456");

        Long categoriaId = crearCategoria(tokenAdmin, "Java");

        registrarUsuario("usuarioA@mail.com");
        String tokenA = obtenerToken("usuarioA@mail.com", "123456");

        Long postId = crearPost(tokenA, categoriaId);

        mockMvc.perform(delete("/post/{id}", postId)
                        .header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/post/{id}", postId)
                        .header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isNotFound());
    }

    @Test
    void crearUnPostConTituloVacioDevuelve400() throws Exception {

        crearUsuarioAdmin("admin@mail.com");
        String token = obtenerToken("admin@mail.com", "123456");

        Long categoriaId = crearCategoria(token, "Java");

        PostRequestDto request = new PostRequestDto();
        request.setDescripcion("Spring Boot");
        request.setCategoriaIds(Set.of(categoriaId));

        mockMvc.perform(post("/post")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void crearUnPostConCategoriasNulasDevuelve400() throws Exception {

        crearUsuarioAdmin("admin@mail.com");
        String token = obtenerToken("admin@mail.com", "123456");

        PostRequestDto request = new PostRequestDto();
        request.setTitulo("Spring Boot");
        request.setDescripcion("Spring Boot");

        mockMvc.perform(post("/post")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void consultarPostPorTituloDevuelvePostCreado() throws Exception {

        crearUsuarioAdmin("admin@mail.com");
        String token = obtenerToken("admin@mail.com", "123456");

        Long postId = crearPost(token);

        mockMvc.perform(get("/post")
                        .param("titulo", "Post 1")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contenido[0].id").value(postId))
                .andExpect(jsonPath("$.contenido[0].titulo").value("Post 1"))
                .andExpect(jsonPath("$.contenido[0].descripcion").value("Descripcion 1"))
                .andExpect(jsonPath("$.totalElementos").value(1));
    }
}
