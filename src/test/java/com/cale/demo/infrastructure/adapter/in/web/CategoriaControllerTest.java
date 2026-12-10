
package com.cale.demo.infrastructure.adapter.in.web;

import com.cale.demo.application.port.in.categoria.*;
import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.domain.Categoria;
import com.cale.demo.infrastructure.adapter.in.web.exception.GlobalExceptionHandler;
import com.cale.demo.application.excepciones.NoAutorizadoException;
import com.cale.demo.application.excepciones.RecursoNoEncontradoException;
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

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CategoriaController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class CategoriaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CrearCategoriaUseCase crearCategoriaUseCase;

    @MockitoBean
    private EliminarCategoriaUseCase eliminarCategoriaUseCase;

    @MockitoBean
    private ObtenerCategoriaUseCase obtenerCategoriaUseCase;

    @MockitoBean
    private ObtenerCategoriasUseCase obtenerCategoriasUseCase;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UsuarioRepositoryPort usuarioRepositoryPort;

    @MockitoBean(name = "jpaMappingContext")
    private JpaMetamodelMappingContext jpaMappingContext;

    @MockitoBean
    private RateLimitService rateLimitService;


    @Test
    void obtenerCategoriasDevuelveListaCorrectamente() throws Exception {

        // Arrange
        List<Categoria> categorias = List.of(
                new Categoria(1L, "Java"),
                new Categoria(2L, "Spring"),
                new Categoria(3L, "Spring Boot")
        );

        when(obtenerCategoriasUseCase.obtenerCategorias())
                .thenReturn(categorias);

        // Act & Assert
        mockMvc.perform(get("/categoria"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].nombre").value("Java"))
                .andExpect(jsonPath("$[1].nombre").value("Spring"))
                .andExpect(jsonPath("$[2].nombre").value("Spring Boot"));

        verify(obtenerCategoriasUseCase).obtenerCategorias();
    }


    @Test
    void obtenerCategoriaPorIdDevuelveCategoriaCorrectamente() throws Exception {

        // Arrange
        Categoria categoria = new Categoria(1L, "Java");

        when(obtenerCategoriaUseCase.obtenerCategoriaPorID(1L))
                .thenReturn(categoria);

        // Act & Assert
        mockMvc.perform(get("/categoria/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre").value("Java"));

        verify(obtenerCategoriaUseCase).obtenerCategoriaPorID(1L);
    }


    @Test
    void obtenerCategoriaInexistenteDevuelve404() throws Exception {

        // Arrange
        when(obtenerCategoriaUseCase.obtenerCategoriaPorID(99L))
                .thenThrow(new RecursoNoEncontradoException(
                        "Categoria no encontrada"
                ));

        // Act & Assert
        mockMvc.perform(get("/categoria/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje")
                        .value("Categoria no encontrada"))
                .andExpect(jsonPath("$.status").value(404));

        verify(obtenerCategoriaUseCase).obtenerCategoriaPorID(99L);
    }


    @Test
    void crearCategoriaDevuelve201Correctamente() throws Exception {

        // Arrange
        Categoria categoria = new Categoria(1L, "Java");

        when(crearCategoriaUseCase.create(
                "Java",
                "pedro@email.com"
        )).thenReturn(categoria);

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        "pedro@email.com",
                        null
                );

        // Act & Assert
        mockMvc.perform(post("/categoria")
                        .principal(authentication)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "nombre": "Java"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre").value("Java"));

        verify(crearCategoriaUseCase)
                .create("Java", "pedro@email.com");
    }


    @Test
    void crearCategoriaSinAutorizacionDevuelve403() throws Exception {

        // Arrange
        when(crearCategoriaUseCase.create(
                "Java",
                "pedro@email.com"
        )).thenThrow(new NoAutorizadoException(
                "No tenés permiso para crear categorías"
        ));

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        "pedro@email.com",
                        null
                );

        // Act & Assert
        mockMvc.perform(post("/categoria")
                        .principal(authentication)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "nombre": "Java"
                                }
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        verify(crearCategoriaUseCase)
                .create("Java", "pedro@email.com");
    }


    @Test
    void eliminarCategoriaDevuelve204Correctamente() throws Exception {

        // Arrange
        doNothing().when(eliminarCategoriaUseCase)
                .eliminarCategoria(1L, "pedro@email.com");

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        "pedro@email.com",
                        null
                );

        // Act & Assert
        mockMvc.perform(delete("/categoria/1")
                        .principal(authentication))
                .andExpect(status().isNoContent());

        verify(eliminarCategoriaUseCase)
                .eliminarCategoria(1L, "pedro@email.com");
    }


    @Test
    void eliminarCategoriaInexistenteDevuelve404() throws Exception {

        // Arrange
        doThrow(new RecursoNoEncontradoException(
                "Categoria no encontrada"
        ))
                .when(eliminarCategoriaUseCase)
                .eliminarCategoria(99L, "pedro@email.com");

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        "pedro@email.com",
                        null
                );

        // Act & Assert
        mockMvc.perform(delete("/categoria/99")
                        .principal(authentication))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        verify(eliminarCategoriaUseCase)
                .eliminarCategoria(99L, "pedro@email.com");
    }
}
