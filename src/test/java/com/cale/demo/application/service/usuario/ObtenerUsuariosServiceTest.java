
package com.cale.demo.application.service.usuario;

import com.cale.demo.application.pagination.PageQuery;
import com.cale.demo.application.pagination.PageResult;
import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.domain.Usuario;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ObtenerUsuariosServiceTest {

    @Test
    void obtenerUsuarios() {

        // Arrange
        UsuarioRepositoryPort usuarioRepositoryPort =
                mock(UsuarioRepositoryPort.class);

        ObtenerUsuariosService service =
                new ObtenerUsuariosService(usuarioRepositoryPort);

        Usuario usuario = new Usuario(
                1L, "Gastón", "gaston@mail.com", 1, "apellido"
        );

        PageQuery pageQuery = new PageQuery(0, 10);

        PageResult<Usuario> pageResult = new PageResult<>(
                List.of(usuario),
                0,
                10,
                1L,
                1
        );

        when(usuarioRepositoryPort.obtenerUsuarios(pageQuery))
                .thenReturn(pageResult);

        // Act
        PageResult<Usuario> resultado =
                service.obtenerUsuarios(pageQuery);

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.getContent().size());
        assertEquals(1, resultado.getTotalPages());
        assertEquals(1, resultado.getTotalElements());
        assertEquals(10, resultado.getSize());

        assertEquals(1L, resultado.getContent().getFirst().getId());
        assertEquals("Gastón", resultado.getContent().getFirst().getNombre());
        assertEquals("apellido", resultado.getContent().getFirst().getApellido());

        verify(usuarioRepositoryPort).obtenerUsuarios(pageQuery);
    }
}
