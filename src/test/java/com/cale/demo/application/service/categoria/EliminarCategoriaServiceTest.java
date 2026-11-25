
package com.cale.demo.application.service.categoria;

import com.cale.demo.application.port.out.categoria.CategoriaRepositoryPort;
import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.domain.Categoria;
import com.cale.demo.domain.Rol;
import com.cale.demo.domain.Usuario;
import com.cale.demo.application.excepciones.NoAutorizadoException;
import com.cale.demo.application.excepciones.RecursoNoEncontradoException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EliminarCategoriaServiceTest {

    @Mock
    private CategoriaRepositoryPort categoriaRepositoryPort;

    @Mock
    private UsuarioRepositoryPort usuarioRepositoryPort;

    @InjectMocks
    private EliminarCategoriaService eliminarCategoriaService;


    @Test
    void adminPuedeEliminarCategoriaCorrectamente() {

        // Arrange
        String email = "admin@email.com";

        Usuario admin = new Usuario(
                1L, "Pedro", email, 10, "Gonzalez"
        );
        admin.setRol(Rol.ADMIN);

        Categoria categoria = new Categoria(1L, "Java");

        when(usuarioRepositoryPort.obtenerUsuarioPorMail(email))
                .thenReturn(Optional.of(admin));

        when(categoriaRepositoryPort.buscarPorId(1L))
                .thenReturn(Optional.of(categoria));

        // Act
        eliminarCategoriaService.eliminarCategoria(1L, email);

        // Assert
        verify(usuarioRepositoryPort).obtenerUsuarioPorMail(email);
        verify(categoriaRepositoryPort).buscarPorId(1L);
        verify(categoriaRepositoryPort).eliminar(categoria);
    }


    @Test
    void usuarioInexistenteNoPuedeEliminarCategoria() {

        // Arrange
        String email = "inexistente@email.com";

        when(usuarioRepositoryPort.obtenerUsuarioPorMail(email))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                RecursoNoEncontradoException.class,
                () -> eliminarCategoriaService.eliminarCategoria(1L, email)
        );

        verifyNoInteractions(categoriaRepositoryPort);
    }


    @Test
    void usuarioSinRolAdminNoPuedeEliminarCategoria() {

        // Arrange
        String email = "usuario@email.com";

        Usuario usuario = new Usuario(
                2L, "Juan", email, 10, "Perez"
        );
        usuario.setRol(Rol.USER);

        when(usuarioRepositoryPort.obtenerUsuarioPorMail(email))
                .thenReturn(Optional.of(usuario));

        // Act & Assert
        assertThrows(
                NoAutorizadoException.class,
                () -> eliminarCategoriaService.eliminarCategoria(1L, email)
        );

        verifyNoInteractions(categoriaRepositoryPort);
    }


    @Test
    void adminNoPuedeEliminarCategoriaInexistente() {

        // Arrange
        String email = "admin@email.com";

        Usuario admin = new Usuario(
                1L, "Pedro", email, 10, "Gonzalez"
        );
        admin.setRol(Rol.ADMIN);

        when(usuarioRepositoryPort.obtenerUsuarioPorMail(email))
                .thenReturn(Optional.of(admin));

        when(categoriaRepositoryPort.buscarPorId(99L))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                RecursoNoEncontradoException.class,
                () -> eliminarCategoriaService.eliminarCategoria(99L, email)
        );

        verify(categoriaRepositoryPort).buscarPorId(99L);
        verify(categoriaRepositoryPort, never()).eliminar(any());
    }
}
