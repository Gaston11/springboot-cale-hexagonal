
package com.cale.demo.infrastructure.adapter.in.web;

import com.cale.demo.application.pagination.PageQuery;
import com.cale.demo.application.pagination.PageResult;
import com.cale.demo.application.port.in.comentario.CrearComentarioUseCase;
import com.cale.demo.application.port.in.comentario.ObtenerComentariosUseCase;
import com.cale.demo.application.port.in.post.*;
import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.domain.Categoria;
import com.cale.demo.domain.Comentario;
import com.cale.demo.domain.Post;
import com.cale.demo.domain.Usuario;
import com.cale.demo.infrastructure.adapter.in.web.exception.GlobalExceptionHandler;
import com.cale.demo.application.excepciones.NoAutorizadoException;
import com.cale.demo.application.excepciones.RecursoNoEncontradoException;
import com.cale.demo.infrastructure.adapter.in.web.mapper.PostWebMapper;
import com.cale.demo.infrastructure.adapter.in.web.rateLimit.RateLimitService;
import com.cale.demo.infrastructure.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.mapping.JpaMetamodelMappingContext;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Set;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PostController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import({
        PostWebMapper.class,
        GlobalExceptionHandler.class
})
class PostControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CrearPostUseCase crearPostUseCase;

    @MockitoBean
    private ObtenerPostsUseCase obtenerPostsUseCase;

    @MockitoBean
    private EliminarPostUseCase eliminarPostUseCase;

    @MockitoBean
    private ActualizarPostUseCase actualizarPostUseCase;

    @MockitoBean
    private CrearComentarioUseCase crearComentarioUseCase;

    @MockitoBean
    private ObtenerComentariosUseCase obtenerComentariosUseCase;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UsuarioRepositoryPort usuarioRepositoryPort;

    @MockitoBean
    private GenerarDescripcionUseCase generarDescripcionUseCase;

    @MockitoBean(name = "jpaMappingContext")
    private JpaMetamodelMappingContext jpaMappingContext;

    @MockitoBean
    private RateLimitService rateLimitService;

    @Test
    void obtenerPostsDevuelveListaCorrectamente() throws Exception {

        // Arrange: preparamos el usuario
        Usuario usuario = new Usuario(
                10L,
                "Pedro",
                "pedro@email.com",
                10,
                "Gonzalez"
        );

        // Preparamos las categorías
        Set<Categoria> categorias = Set.of(
                new Categoria(1L, "Java"),
                new Categoria(2L, "Spring")
        );

        // Preparamos el post
        Post post = new Post(
                "Aprendiendo Spring Boot",
                "Contenido de prueba",
                usuario,
                categorias
        );

        post.setId(100L);

        // Creamos una página simulada
        PageResult<Post> pageResult = new PageResult<>(
                List.of(post),
                0,
                10,
                0L,
                0
        );

        when(obtenerPostsUseCase.obtenerPosts(
                any(PageQuery.class),
                isNull(),
                isNull()
        )).thenReturn(pageResult);

        // Act & Assert
        mockMvc.perform(get("/post"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contenido[0].id").value(100))
                .andExpect(jsonPath("$.contenido[0].titulo")
                        .value("Aprendiendo Spring Boot"))
                .andExpect(jsonPath("$.contenido[0].usuario.id").value(10))
                .andExpect(jsonPath("$.contenido[0].usuario.nombre")
                        .value("Pedro"))
                .andExpect(jsonPath("$.contenido[0].nombreCategorias[0]")
                        .exists())
                .andExpect(jsonPath("$.contenido[0].nombreCategorias.length()")
                        .value(2));

        // Verificamos que se haya invocado el caso de uso
        verify(obtenerPostsUseCase).obtenerPosts(
                any(PageQuery.class),
                isNull(),
                isNull()
        );
    }

    @Test
    void obtenerPostsPermiteFiltrarPorTituloYUsuario() throws Exception {

        // Arrange
        PageQuery pageQuery = new PageQuery(0, 10);

        PageResult<Post> pageResult = new PageResult<>(
                List.of(),
                0,
                10,
                0L,
                0
        );

        when(obtenerPostsUseCase.obtenerPosts(
                any(PageQuery.class),
                eq("Java"),
                eq(10L)
        )).thenReturn(pageResult);

        // Act & Assert
        mockMvc.perform(get("/post")
                        .param("titulo", "Java")
                        .param("usuarioId", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contenido").isEmpty());

        verify(obtenerPostsUseCase).obtenerPosts(
                any(PageQuery.class),
                eq("Java"),
                eq(10L)
        );
    }

    @Test
    void obtenerPostPorIdDevuelvePostCorrectamente() throws Exception {

        // Arrange
        Usuario usuario = new Usuario(
                10L,
                "Pedro",
                "pedro@email.com",
                10,
                "Gonzalez"
        );

        Set<Categoria> categorias = Set.of(
                new Categoria(1L, "Java"),
                new Categoria(2L, "Spring")
        );

        Post post = new Post(
                "Aprendiendo Spring Boot",
                "Contenido de prueba",
                usuario,
                categorias
        );

        post.setId(100L);

        when(obtenerPostsUseCase.obtenerPostPorID(100L))
                .thenReturn(post);

        // Act & Assert
        mockMvc.perform(get("/post/100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(100))
                .andExpect(jsonPath("$.titulo")
                        .value("Aprendiendo Spring Boot"))
                .andExpect(jsonPath("$.descripcion")
                        .value("Contenido de prueba"))
                .andExpect(jsonPath("$.usuario.id").value(10))
                .andExpect(jsonPath("$.usuario.nombre").value("Pedro"))
                .andExpect(jsonPath("$.nombreCategorias.length()").value(2));

        verify(obtenerPostsUseCase).obtenerPostPorID(100L);
    }

    @Test
    void obtenerPostPorIdInexistenteDevuelve404() throws Exception {

        // Arrange
        when(obtenerPostsUseCase.obtenerPostPorID(999L))
                .thenThrow(new RecursoNoEncontradoException(
                        "Post no encontrado"
                ));

        // Act & Assert
        mockMvc.perform(get("/post/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje")
                        .value("Post no encontrado"))
                .andExpect(jsonPath("$.status").value(404));

        verify(obtenerPostsUseCase).obtenerPostPorID(999L);
    }

    @Test
    void eliminarPostDevuelve204Correctamente() throws Exception {

        // Arrange
        doNothing().when(eliminarPostUseCase)
                .eliminarPost(100L, "pedro@email.com");

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        "pedro@email.com",
                        null
                );

        // Act & Assert
        mockMvc.perform(delete("/post/100")
                        .principal(authentication))
                .andExpect(status().isNoContent());

        verify(eliminarPostUseCase)
                .eliminarPost(100L, "pedro@email.com");
    }

    @Test
    void eliminarPostNoAutorizadoDevuelve403() throws Exception {

        // Arrange
        doThrow(new NoAutorizadoException(
                "No tenés permiso para eliminar este post"
        ))
                .when(eliminarPostUseCase)
                .eliminarPost(100L, "pedro@email.com");

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        "pedro@email.com",
                        null
                );

        // Act & Assert
        mockMvc.perform(delete("/post/100")
                        .principal(authentication))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        verify(eliminarPostUseCase)
                .eliminarPost(100L, "pedro@email.com");
    }

    @Test
    void crearPostDevuelve201Correctamente() throws Exception {

        // Arrange
        Usuario usuario = new Usuario(
                10L,
                "Pedro",
                "pedro@email.com",
                10,
                "Gonzalez"
        );

        Set<Categoria> categorias = Set.of(
                new Categoria(1L, "Java"),
                new Categoria(2L, "Spring")
        );

        Post post = new Post(
                "Aprendiendo Spring Boot",
                "Contenido de prueba",
                usuario,
                categorias
        );
        post.setId(100L);

        when(crearPostUseCase.createPost(
                any(CrearPostCommand.class),
                eq("pedro@email.com")
        )).thenReturn(post);

        // Act & Assert
        mockMvc.perform(post("/post")
                        .principal(new UsernamePasswordAuthenticationToken(
                                "pedro@email.com",
                                null
                        ))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "titulo": "Aprendiendo Spring Boot",
                                "descripcion": "Contenido de prueba",
                                "categoriaIds": [1, 2]
                            }
                            """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(100))
                .andExpect(jsonPath("$.titulo")
                        .value("Aprendiendo Spring Boot"))
                .andExpect(jsonPath("$.descripcion")
                        .value("Contenido de prueba"))
                .andExpect(jsonPath("$.usuario.id").value(10))
                .andExpect(jsonPath("$.usuario.nombre").value("Pedro"))
                .andExpect(jsonPath("$.nombreCategorias.length()").value(2));

        verify(crearPostUseCase).createPost(
                any(CrearPostCommand.class),
                eq("pedro@email.com")
        );
    }

    @Test
    void crearPostSinTituloDevuelve400() throws Exception {

        mockMvc.perform(post("/post")
                        .principal(() -> "pedro@email.com")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "descripcion": "Contenido de prueba",
                                "categoriaIds": [1, 2]
                            }
                            """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(crearPostUseCase);
    }


    @Test
    void actualizarPostDevuelve200Correctamente() throws Exception {

        // Arrange
        Usuario usuario = new Usuario(
                10L,
                "Pedro",
                "pedro@email.com",
                10,
                "Gonzalez"
        );

        Set<Categoria> categorias = Set.of(
                new Categoria(1L, "Java"),
                new Categoria(2L, "Spring")
        );

        Post postActualizado = new Post(
                "Spring Boot avanzado",
                "Contenido actualizado",
                usuario,
                categorias
        );

        postActualizado.setId(100L);

        when(actualizarPostUseCase.actualizarPost(
                any(ActualizarPostCommand.class),
                eq(100L),
                eq("pedro@email.com")
        )).thenReturn(postActualizado);

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        "pedro@email.com",
                        null
                );

        // Act & Assert
        mockMvc.perform(put("/post/100")
                        .principal(authentication)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "titulo": "Spring Boot avanzado",
                                "descripcion": "Contenido actualizado",
                                "categoriaIds": [1, 2]
                            }
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(100))
                .andExpect(jsonPath("$.titulo")
                        .value("Spring Boot avanzado"))
                .andExpect(jsonPath("$.descripcion")
                        .value("Contenido actualizado"))
                .andExpect(jsonPath("$.usuario.id").value(10))
                .andExpect(jsonPath("$.usuario.nombre").value("Pedro"))
                .andExpect(jsonPath("$.nombreCategorias.length()").value(2));

        verify(actualizarPostUseCase).actualizarPost(
                any(ActualizarPostCommand.class),
                eq(100L),
                eq("pedro@email.com")
        );
    }


    @Test
    void actualizarPostSinAutorizacionDevuelve403() throws Exception {

        // Arrange
        doThrow(new NoAutorizadoException(
                "No tenés permiso para editar este post"
        ))
                .when(actualizarPostUseCase)
                .actualizarPost(
                        any(ActualizarPostCommand.class),
                        eq(100L),
                        eq("pedro@email.com")
                );

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        "pedro@email.com",
                        null
                );

        // Act & Assert
        mockMvc.perform(put("/post/100")
                        .principal(authentication)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "titulo": "Spring Boot avanzado",
                                "descripcion": "Contenido actualizado",
                                "categoriaIds": [1, 2]
                            }
                            """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        verify(actualizarPostUseCase).actualizarPost(
                any(ActualizarPostCommand.class),
                eq(100L),
                eq("pedro@email.com")
        );
    }


    @Test
    void crearComentarioDevuelve201Correctamente() throws Exception {

        // Arrange
        Usuario usuario = new Usuario(
                10L,
                "Pedro",
                "pedro@email.com",
                10,
                "Gonzalez"
        );

        Post post = new Post(
                "Aprendiendo Spring Boot",
                "Contenido de prueba",
                usuario,
                Set.of(new Categoria(1L, "Java"))
        );
        post.setId(100L);

        Comentario comentario = new Comentario(
                50L,
                "Excelente publicación",
                usuario,
                post
        );

        when(crearComentarioUseCase.crearComentario(
                eq(100L),
                any(String.class),
                eq("pedro@email.com")
        )).thenReturn(comentario);

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        "pedro@email.com",
                        null
                );

        // Act & Assert
        mockMvc.perform(post("/post/100/comentarios")
                        .principal(authentication)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "comentario": "Excelente publicación"
                            }
                            """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(50))
                .andExpect(jsonPath("$.comentario")
                        .value("Excelente publicación"));

        verify(crearComentarioUseCase).crearComentario(
                eq(100L),
                any(String.class),
                eq("pedro@email.com")
        );
    }


    @Test
    void crearComentarioEnPostInexistenteDevuelve404() throws Exception {

        // Arrange
        when(crearComentarioUseCase.crearComentario(
                eq(999L),
                any(String.class),
                eq("pedro@email.com")
        )).thenThrow(new RecursoNoEncontradoException(
                "Post no encontrado"
        ));

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        "pedro@email.com",
                        null
                );

        // Act & Assert
        mockMvc.perform(post("/post/999/comentarios")
                        .principal(authentication)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "comentario": "Excelente publicación"
                            }
                            """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje")
                        .value("Post no encontrado"))
                .andExpect(jsonPath("$.status").value(404));

        verify(crearComentarioUseCase).crearComentario(
                eq(999L),
                any(String.class),
                eq("pedro@email.com")
        );
    }


    @Test
    void obtenerComentariosDevuelveListaCorrectamente() throws Exception {

        // Arrange
        Usuario usuario = new Usuario(
                10L,
                "Pedro",
                "pedro@email.com",
                10,
                "Gonzalez"
        );

        Post post = new Post(
                "Aprendiendo Spring Boot",
                "Contenido de prueba",
                usuario,
                Set.of()
        );

        post.setId(100L);

        List<Comentario> comentarios = List.of(
                new Comentario(1L, "Excelente post", usuario, post),
                new Comentario(2L, "Muy interesante", usuario, post)
        );

        when(obtenerComentariosUseCase.obtenerComentarios(100L))
                .thenReturn(comentarios);

        // Act & Assert
        mockMvc.perform(get("/post/100/comentarios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].comentario")
                        .value("Excelente post"))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].comentario")
                        .value("Muy interesante"));

        verify(obtenerComentariosUseCase)
                .obtenerComentarios(100L);
    }

    @Test
    void obtenerComentariosSinResultadosDevuelveListaVacia() throws Exception {

        // Arrange
        when(obtenerComentariosUseCase.obtenerComentarios(100L))
                .thenReturn(List.of());

        // Act & Assert
        mockMvc.perform(get("/post/100/comentarios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        verify(obtenerComentariosUseCase)
                .obtenerComentarios(100L);
    }





}
