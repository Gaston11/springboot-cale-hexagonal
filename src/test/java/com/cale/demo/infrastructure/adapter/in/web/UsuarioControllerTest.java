
package com.cale.demo.infrastructure.adapter.in.web;

import com.cale.demo.application.pagination.PageQuery;
import com.cale.demo.application.pagination.PageResult;
import com.cale.demo.application.port.in.usuario.*;
import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.domain.Usuario;
import com.cale.demo.infrastructure.adapter.in.web.exception.GlobalExceptionHandler;
import com.cale.demo.application.excepciones.NoAutorizadoException;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.UsuarioResponseDto;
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

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UsuarioController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class UsuarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ObtenerUsuariosUseCase obtenerUsuariosUseCase;

    @MockitoBean
    private ObtenerUsuarioUseCase obtenerUsuarioUseCase;

    @MockitoBean
    private ObtenerUsuarioPorPrioridadUseCase obtenerUsuarioPorPrioridadUseCase;

    @MockitoBean
    private EliminarUsuarioUseCase eliminarUsuarioUseCase;

    @MockitoBean
    private ActualizarPrioridadUseCase actualizarPrioridadUseCase;

    // Dependencias necesarias para el contexto de Spring
    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UsuarioRepositoryPort usuarioRepositoryPort;

    @MockitoBean(name = "jpaMappingContext")
    private JpaMetamodelMappingContext jpaMappingContext;

    @MockitoBean
    private RateLimitService rateLimitService;

    @Test
    void obtenerUsuariosDevuelveListaCorrectamente() throws Exception {

        // Arrange
        Usuario usuario1 = new Usuario(
                1L, "Pedro", "pedro@email.com", 10, "Gonzalez"
        );

        Usuario usuario2 = new Usuario(
                2L, "Maria", "maria@email.com", 20, "Lopez"
        );

        PageResult<Usuario> pagina = new PageResult<>(
                List.of(usuario1,usuario2),
                0,
                10,
                1L,
                1
        );

        when(obtenerUsuariosUseCase.obtenerUsuarios(any(PageQuery.class)))
                .thenReturn(pagina);

        // Act & Assert
        mockMvc.perform(get("/usuario"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contenido.length()").value(2))
                .andExpect(jsonPath("$.contenido[0].id").value(1))
                .andExpect(jsonPath("$.contenido[0].nombre").value("Pedro"))
                .andExpect(jsonPath("$.contenido[1].id").value(2))
                .andExpect(jsonPath("$.contenido[1].nombre").value("Maria"));

        verify(obtenerUsuariosUseCase)
                .obtenerUsuarios(any(PageQuery.class));
    }


    @Test
    void obtenerUsuarioPorIdDevuelveUsuarioCorrectamente() throws Exception {

        // Arrange
        Usuario usuario = new Usuario(
                10L, "Pedro", "pedro@email.com", 10, "Gonzalez"
        );

        when(obtenerUsuarioUseCase.obtenerPorId(10L))
                .thenReturn(usuario);

        // Act & Assert
        mockMvc.perform(get("/usuario/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.nombre").value("Pedro"));

        verify(obtenerUsuarioUseCase).obtenerPorId(10L);
    }


    @Test
    void obtenerUsuarioPorPrioridadDevuelveListaCorrectamente() throws Exception {

        // Arrange
        List<Usuario> usuarios = List.of(
                new Usuario(1L, "Pedro", "pedro@email.com", 10, "Gonzalez"),
                new Usuario(2L, "Maria", "maria@email.com", 10, "Lopez")
        );

        when(obtenerUsuarioPorPrioridadUseCase.obtenerUsuariosPorPrioridad(10))
                .thenReturn(usuarios);

        // Act & Assert
        mockMvc.perform(get("/usuario/query")
                        .param("prioridad", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].nombre").value("Pedro"))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].nombre").value("Maria"));

        verify(obtenerUsuarioPorPrioridadUseCase)
                .obtenerUsuariosPorPrioridad(10);
    }

    @Test
    void eliminarUsuarioDevuelve204Correctamente() throws Exception {

        // Arrange
        doNothing().when(eliminarUsuarioUseCase)
                .eliminarUsuario(10L, "pedro@email.com");

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        "pedro@email.com",
                        null
                );

        // Act & Assert
        mockMvc.perform(delete("/usuario/10")
                        .principal(authentication))
                .andExpect(status().isNoContent());

        verify(eliminarUsuarioUseCase)
                .eliminarUsuario(10L, "pedro@email.com");
    }

    @Test
    void eliminarUsuarioSinAutorizacionDevuelve403() throws Exception {

        doThrow(new NoAutorizadoException(
                "No tenés permiso para eliminar este usuario"
        ))
                .when(eliminarUsuarioUseCase)
                .eliminarUsuario(10L, "pedro@email.com");

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        "pedro@email.com",
                        null
                );

        mockMvc.perform(delete("/usuario/10")
                        .principal(authentication))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        verify(eliminarUsuarioUseCase)
                .eliminarUsuario(10L, "pedro@email.com");
    }

    @Test
    void actualizarPrioridadDevuelveUsuarioCorrectamente() throws Exception {

        // Arrange
        UsuarioResponseDto response = new UsuarioResponseDto();
        response.setId(10L);
        response.setNombre("Pedro");

        Usuario usuario = new Usuario(10L,"Pedro","pedro@email.com", 10, "Gonzalez");

        when(actualizarPrioridadUseCase.actualizarPrioridad(
                eq(10L),
                any(Integer.class),
                eq("pedro@email.com")
        )).thenReturn(usuario);

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        "pedro@email.com",
                        null
                );

        // Act & Assert
        mockMvc.perform(patch("/usuario/10/prioridad")
                        .principal(authentication)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "prioridad": 20
                            }
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.nombre").value("Pedro"));

        verify(actualizarPrioridadUseCase).actualizarPrioridad(
                eq(10L),
                any(Integer.class),
                eq("pedro@email.com")
        );
    }

    @Test
    void actualizarPrioridadSinAutorizacionDevuelve403() throws Exception {

        doThrow(new NoAutorizadoException(
                "No tenés permiso para actualizar la prioridad"
        ))
                .when(actualizarPrioridadUseCase)
                .actualizarPrioridad(
                        eq(10L),
                        any(Integer.class),
                        eq("pedro@email.com")
                );

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        "pedro@email.com",
                        null
                );

        mockMvc.perform(patch("/usuario/10/prioridad")
                        .principal(authentication)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "prioridad": 20
                            }
                            """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        verify(actualizarPrioridadUseCase).actualizarPrioridad(
                eq(10L),
                any(Integer.class),
                eq("pedro@email.com")
        );
    }
}
