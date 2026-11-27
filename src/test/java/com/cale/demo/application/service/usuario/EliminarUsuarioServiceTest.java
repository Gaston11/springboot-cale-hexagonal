
package com.cale.demo.application.service.usuario;

import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.domain.Rol;
import com.cale.demo.domain.Usuario;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EliminarUsuarioServiceTest {

    @Test
    void adminPuedeEliminarUsuarioCorrectamente() {

        // Arrange
        UsuarioRepositoryPort usuarioRepositoryPort =
                mock(UsuarioRepositoryPort.class);

        EliminarUsuarioService service =
                new EliminarUsuarioService(usuarioRepositoryPort);

        String email = "admin@mail.com";

        Usuario admin = new Usuario(
                10L, "Admin", email, 1, "Apellido"
        );
        admin.setRol(Rol.ADMIN);

        when(usuarioRepositoryPort.obtenerUsuarioPorMail(email))
                .thenReturn(java.util.Optional.of(admin));

        // Act
        service.eliminarUsuario(1L, email);

        // Assert
        verify(usuarioRepositoryPort).obtenerUsuarioPorMail(email);
        verify(usuarioRepositoryPort).eliminarUsuario(1L);
    }
}
