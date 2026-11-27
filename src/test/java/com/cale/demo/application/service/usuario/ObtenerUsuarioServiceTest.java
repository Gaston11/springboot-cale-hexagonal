
package com.cale.demo.application.service.usuario;

import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.domain.Usuario;
import com.cale.demo.application.excepciones.RecursoNoEncontradoException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ObtenerUsuarioServiceTest {

    @Test
    void obtenerUsuarioPorId() {

        // Arrange
        UsuarioRepositoryPort usuarioRepositoryPort =
                mock(UsuarioRepositoryPort.class);

        ObtenerUsuarioService service =
                new ObtenerUsuarioService(usuarioRepositoryPort);

        Usuario usuario = new Usuario(
                1L, "Gastón", "gaston@mail.com", 1, "apellido"
        );

        when(usuarioRepositoryPort.obtenerUsuarioPorId(1L))
                .thenReturn(usuario);

        // Act
        Usuario resultado = service.obtenerPorId(1L);

        // Assert
        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        assertEquals("Gastón", resultado.getNombre());
        assertEquals("apellido", resultado.getApellido());
        assertEquals("gaston@mail.com", resultado.getEmail());

        verify(usuarioRepositoryPort).obtenerUsuarioPorId(1L);
    }

    @Test
    void obtenerUsuarioPorIdLanzaExcepcionSiNoExiste() {

        // Arrange
        UsuarioRepositoryPort usuarioRepositoryPort =
                mock(UsuarioRepositoryPort.class);

        ObtenerUsuarioService service =
                new ObtenerUsuarioService(usuarioRepositoryPort);

        when(usuarioRepositoryPort.obtenerUsuarioPorId(1L))
                .thenThrow(RecursoNoEncontradoException.class);

        // Act & Assert
        assertThrows(
                RecursoNoEncontradoException.class,
                () -> service.obtenerPorId(1L)
        );

        verify(usuarioRepositoryPort).obtenerUsuarioPorId(1L);
    }
}
