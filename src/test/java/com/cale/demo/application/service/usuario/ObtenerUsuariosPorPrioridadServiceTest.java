
package com.cale.demo.application.service.usuario;

import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.domain.Usuario;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ObtenerUsuariosPorPrioridadServiceTest {

    @Test
    void obtenerUsuariosPorPrioridad() {

        // Arrange
        UsuarioRepositoryPort usuarioRepositoryPort =
                mock(UsuarioRepositoryPort.class);

        ObtenerUsuariosPorPrioridadService service =
                new ObtenerUsuariosPorPrioridadService(usuarioRepositoryPort);

        Usuario usuario1 = new Usuario(
                1L, "uno", "uno@mail.com", 1, "apellido1"
        );

        Usuario usuario2 = new Usuario(
                2L, "dos", "dos@mail.com", 2, "apellido2"
        );

        when(usuarioRepositoryPort.obtenerUsuariosPorPrioridad(1))
                .thenReturn(List.of(usuario1));

        when(usuarioRepositoryPort.obtenerUsuariosPorPrioridad(2))
                .thenReturn(List.of(usuario2));

        // Act
        List<Usuario> resultado1 =
                service.obtenerUsuariosPorPrioridad(1);

        List<Usuario> resultado2 =
                service.obtenerUsuariosPorPrioridad(2);

        // Assert
        assertNotNull(resultado1);
        assertNotNull(resultado2);

        assertEquals(1, resultado1.size());
        assertEquals(1, resultado2.size());

        assertEquals(1, resultado1.get(0).getPrioridad());
        assertEquals(2, resultado2.get(0).getPrioridad());

        assertEquals("uno", resultado1.get(0).getNombre());
        assertEquals("dos", resultado2.get(0).getNombre());

        verify(usuarioRepositoryPort).obtenerUsuariosPorPrioridad(1);
        verify(usuarioRepositoryPort).obtenerUsuariosPorPrioridad(2);
    }
}
