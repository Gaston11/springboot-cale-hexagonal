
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
class CrearCategoriaServiceTest {

    @Mock
    private CategoriaRepositoryPort categoriaRepositoryPort;

    @Mock
    private UsuarioRepositoryPort usuarioRepositoryPort;

    @InjectMocks
    private CrearCategoriaService crearCategoriaService;


    @Test
    void adminPuedeCrearCategoriaCorrectamente() {

        // Arrange
        String email = "admin@email.com";

        Usuario admin = new Usuario(
                1L,
                "Pedro",
                email,
                10,
                "Gonzalez"
        );

        admin.setRol(Rol.ADMIN);

        Categoria categoriaGuardada = new Categoria(
                1L,
                "Java"
        );

        when(usuarioRepositoryPort.obtenerUsuarioPorMail(email))
                .thenReturn(Optional.of(admin));

        when(categoriaRepositoryPort.crear(any(Categoria.class)))
                .thenReturn(categoriaGuardada);

        // Act
        Categoria resultado = crearCategoriaService.create(
                "Java",
                email
        );

        // Assert
        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        assertEquals("Java", resultado.getNombre());

        verify(usuarioRepositoryPort).obtenerUsuarioPorMail(email);
        verify(categoriaRepositoryPort).crear(argThat(
                categoria -> categoria.getNombre().equals("Java")
        ));
    }


    @Test
    void usuarioInexistenteNoPuedeCrearCategoria() {

        // Arrange
        String email = "inexistente@email.com";

        when(usuarioRepositoryPort.obtenerUsuarioPorMail(email))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                RecursoNoEncontradoException.class,
                () -> crearCategoriaService.create("Java", email)
        );

        verify(usuarioRepositoryPort).obtenerUsuarioPorMail(email);
        verifyNoInteractions(categoriaRepositoryPort);
    }


    @Test
    void usuarioSinRolAdminNoPuedeCrearCategoria() {

        // Arrange
        String email = "usuario@email.com";

        Usuario usuario = new Usuario(
                2L,
                "Juan",
                email,
                10,
                "Perez"
        );

        usuario.setRol(Rol.USER);

        when(usuarioRepositoryPort.obtenerUsuarioPorMail(email))
                .thenReturn(Optional.of(usuario));

        // Act & Assert
        assertThrows(
                NoAutorizadoException.class,
                () -> crearCategoriaService.create("Java", email)
        );

        verify(usuarioRepositoryPort).obtenerUsuarioPorMail(email);
        verifyNoInteractions(categoriaRepositoryPort);
    }
}
