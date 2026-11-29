
package com.cale.demo.application.service.usuario;

import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.domain.Rol;
import com.cale.demo.domain.Usuario;
import com.cale.demo.application.excepciones.NoAutorizadoException;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ActualizarPrioridadServiceTest {

    @Test
    void adminPuedeActualizarPrioridadCorrectamente() {

        // Arrange
        UsuarioRepositoryPort usuarioRepositoryPort =
                mock(UsuarioRepositoryPort.class);

        ActualizarPrioridadService service =
                new ActualizarPrioridadService(usuarioRepositoryPort);

        String email = "admin@admin.com";

        Usuario admin = new Usuario(
                10L, "Admin", email, 1, "Apellido"
        );
        admin.setRol(Rol.ADMIN);

        Usuario usuario = new Usuario(
                1L, "Nombre", "otro@mail.com", 1, "Otro"
        );

        Usuario usuarioActualizado = new Usuario(
                1L, "Nombre", "otro@mail.com", 3, "Otro"
        );

        Integer prioridad = 3;

        when(usuarioRepositoryPort.obtenerUsuarioPorMail(email))
                .thenReturn(Optional.of(admin));

        when(usuarioRepositoryPort.actualizarPrioridad(1L, prioridad))
                .thenReturn(usuarioActualizado);

        // Act
        Usuario resultado =
                service.actualizarPrioridad(1L, prioridad, email);

        // Assert
        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        assertEquals("Nombre", resultado.getNombre());
        assertEquals(3, resultado.getPrioridad());

        verify(usuarioRepositoryPort).obtenerUsuarioPorMail(email);
        verify(usuarioRepositoryPort).actualizarPrioridad(1L, prioridad);
    }

    @Test
    void usuarioNoPuedeActualizarPrioridad() {

        // Arrange
        UsuarioRepositoryPort usuarioRepositoryPort =
                mock(UsuarioRepositoryPort.class);

        ActualizarPrioridadService service =
                new ActualizarPrioridadService(usuarioRepositoryPort);

        String email = "user@user.com";

        Usuario usuarioActual = new Usuario(
                10L, "User", email, 1, "Apellido"
        );
        usuarioActual.setRol(Rol.USER);

        when(usuarioRepositoryPort.obtenerUsuarioPorMail(email))
                .thenReturn(Optional.of(usuarioActual));

        // Act & Assert
        assertThrows(
                NoAutorizadoException.class,
                () -> service.actualizarPrioridad(1L, 3, email)
        );

        verify(usuarioRepositoryPort).obtenerUsuarioPorMail(email);

        verify(usuarioRepositoryPort, never())
                .actualizarPrioridad(anyLong(), anyInt());
    }
}
