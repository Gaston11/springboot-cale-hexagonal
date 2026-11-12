
package com.cale.demo.infrastructure.adapter.in.web;

import com.cale.demo.application.port.in.comentario.*;
import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.domain.Comentario;
import com.cale.demo.domain.Post;
import com.cale.demo.domain.Usuario;
import com.cale.demo.excepciones.GlobalExceptionHandler;
import com.cale.demo.excepciones.NoAutorizadoException;
import com.cale.demo.excepciones.RecursoNoEncontradoException;
import com.cale.demo.infrastructure.adapter.in.web.dto.request.ComentarioRequestDto;
import com.cale.demo.security.JwtService;
import com.cale.demo.services.ComentarioService;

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

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ComentarioController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class ComentarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EliminarComentarioUseCase eliminarComentarioUseCase;

    @MockitoBean
    private ActualizarComentarioUseCase actualizarComentarioUseCase;

    // Dependencia presente en el controller mediante @Autowired
    @MockitoBean
    private ComentarioService comentarioService;

    // Dependencias necesarias para el contexto
    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UsuarioRepositoryPort usuarioRepositoryPort;

    @MockitoBean(name = "jpaMappingContext")
    private JpaMetamodelMappingContext jpaMappingContext;


    @Test
    void eliminarComentarioDevuelve204Correctamente() throws Exception {

        // Arrange
        doNothing().when(eliminarComentarioUseCase)
                .eliminarComentario(10L, "pedro@email.com");

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        "pedro@email.com",
                        null
                );

        // Act & Assert
        mockMvc.perform(delete("/comentarios/10")
                        .principal(authentication))
                .andExpect(status().isNoContent());

        verify(eliminarComentarioUseCase)
                .eliminarComentario(10L, "pedro@email.com");
    }


    @Test
    void eliminarComentarioInexistenteDevuelve404() throws Exception {

        // Arrange
        doThrow(new RecursoNoEncontradoException(
                "Comentario no encontrado"
        ))
                .when(eliminarComentarioUseCase)
                .eliminarComentario(10L, "pedro@email.com");

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        "pedro@email.com",
                        null
                );

        // Act & Assert
        mockMvc.perform(delete("/comentarios/10")
                        .principal(authentication))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje")
                        .value("Comentario no encontrado"))
                .andExpect(jsonPath("$.status").value(404));

        verify(eliminarComentarioUseCase)
                .eliminarComentario(10L, "pedro@email.com");
    }


    @Test
    void editarComentarioDevuelve200Correctamente() throws Exception {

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
                java.util.Set.of()
        );
        post.setId(100L);

        Comentario comentario = new Comentario(
                50L,
                "Comentario actualizado",
                usuario,
                post
        );

        when(actualizarComentarioUseCase.editarComentario(
                eq(50L),
                any(ComentarioRequestDto.class),
                eq("pedro@email.com")
        )).thenReturn(comentario);

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        "pedro@email.com",
                        null
                );

        // Act & Assert
        mockMvc.perform(put("/comentarios/50")
                        .principal(authentication)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "comentario": "Comentario actualizado"
                            }
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(50))
                .andExpect(jsonPath("$.comentario")
                        .value("Comentario actualizado"));

        verify(actualizarComentarioUseCase).editarComentario(
                eq(50L),
                any(ComentarioRequestDto.class),
                eq("pedro@email.com")
        );
    }


    @Test
    void editarComentarioInexistenteDevuelve404() throws Exception {

        // Arrange
        doThrow(new RecursoNoEncontradoException(
                "Comentario no encontrado"
        ))
                .when(actualizarComentarioUseCase)
                .editarComentario(
                        eq(50L),
                        any(ComentarioRequestDto.class),
                        eq("pedro@email.com")
                );

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        "pedro@email.com",
                        null
                );

        // Act & Assert
        mockMvc.perform(put("/comentarios/50")
                        .principal(authentication)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "comentario": "Comentario actualizado"
                            }
                            """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje")
                        .value("Comentario no encontrado"))
                .andExpect(jsonPath("$.status").value(404));

        verify(actualizarComentarioUseCase).editarComentario(
                eq(50L),
                any(ComentarioRequestDto.class),
                eq("pedro@email.com")
        );
    }


    @Test
    void editarComentarioVacioDevuelve400() throws Exception {

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        "pedro@email.com",
                        null
                );

        mockMvc.perform(put("/comentarios/50")
                        .principal(authentication)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "comentario": ""
                            }
                            """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(actualizarComentarioUseCase);
    }


}
