
package com.cale.demo.application.service.post;

import com.cale.demo.application.port.in.post.ActualizarPostCommand;
import com.cale.demo.application.port.out.categoria.CategoriaRepositoryPort;
import com.cale.demo.application.port.out.post.PostRepositoryPort;
import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.domain.Categoria;
import com.cale.demo.domain.Post;
import com.cale.demo.domain.Rol;
import com.cale.demo.domain.Usuario;
import com.cale.demo.application.excepciones.NoAutorizadoException;
import com.cale.demo.application.excepciones.OperacionInvalidaException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ActualizarPostServiceTest {

    @Mock
    private PostRepositoryPort postRepositoryPort;

    @Mock
    private UsuarioRepositoryPort usuarioRepositoryPort;

    @Mock
    private CategoriaRepositoryPort categoriaRepositoryPort;

    @Mock
    private Usuario usuario;

    @Mock
    private Usuario autorPost;

    @Mock
    private Post post;

    @Mock
    private Categoria categoria1;

    @Mock
    private Categoria categoria2;

    @InjectMocks
    private ActualizarPostService actualizarPostService;

    @BeforeEach
    void setUp() {
        when(postRepositoryPort.findPostById(1L))
                .thenReturn(post);

        when(usuarioRepositoryPort.obtenerUsuarioPorMail("usuario@mail.com"))
                .thenReturn(Optional.of(usuario));

        when(post.getUsuario()).thenReturn(autorPost);
    }

    @Test
    void usuarioPuedeActualizarSuPropioPost() {
        when(usuario.getId()).thenReturn(1L);
        when(autorPost.getId()).thenReturn(1L);
        when(usuario.getRol()).thenReturn(Rol.USER);

        when(categoriaRepositoryPort.buscarPorId(10L))
                .thenReturn(Optional.of(categoria1));

        when(postRepositoryPort.actualizarPost(post))
                .thenReturn(post);

        ActualizarPostCommand command = new ActualizarPostCommand(
                "Nuevo título",
                "Nueva descripción",
                Set.of(10L)
        );

        Post resultado = actualizarPostService.actualizarPost(
                command, 1L, "usuario@mail.com"
        );

        assertNotNull(resultado);

        verify(post).actualizar(
                eq("Nuevo título"),
                eq("Nueva descripción"),
                argThat(categorias ->
                        categorias.size() == 1 &&
                                categorias.contains(categoria1)
                )
        );
    }

    @Test
    void usuarioNoPuedeActualizarPostDeOtroUsuario() {
        when(usuario.getId()).thenReturn(1L);
        when(autorPost.getId()).thenReturn(2L);
        when(usuario.getRol()).thenReturn(Rol.USER);

        ActualizarPostCommand command = new ActualizarPostCommand(
                "Nuevo título",
                "Nueva descripción",
                Set.of(10L)
        );

        assertThrows(NoAutorizadoException.class, () ->
                actualizarPostService.actualizarPost(
                        command, 1L, "usuario@mail.com"
                )
        );

        verify(postRepositoryPort, never()).actualizarPost(any());
        verifyNoInteractions(categoriaRepositoryPort);
    }

    @Test
    void adminPuedeActualizarPostDeOtroUsuario() {
        when(usuario.getId()).thenReturn(1L);
        when(autorPost.getId()).thenReturn(2L);
        when(usuario.getRol()).thenReturn(Rol.ADMIN);

        when(categoriaRepositoryPort.buscarPorId(10L))
                .thenReturn(Optional.of(categoria1));

        when(postRepositoryPort.actualizarPost(post))
                .thenReturn(post);

        ActualizarPostCommand command = new ActualizarPostCommand(
                "Título actualizado por admin",
                "Descripción actualizada por admin",
                Set.of(10L)
        );

        Post resultado = actualizarPostService.actualizarPost(
                command, 1L, "usuario@mail.com"
        );

        assertNotNull(resultado);

        verify(postRepositoryPort).actualizarPost(post);
    }

    @Test
    void deberiaReemplazarLasCategoriasDelPost() {
        when(usuario.getId()).thenReturn(1L);
        when(autorPost.getId()).thenReturn(1L);
        when(usuario.getRol()).thenReturn(Rol.USER);

        when(categoriaRepositoryPort.buscarPorId(10L))
                .thenReturn(Optional.of(categoria1));

        when(categoriaRepositoryPort.buscarPorId(20L))
                .thenReturn(Optional.of(categoria2));

        when(postRepositoryPort.actualizarPost(post))
                .thenReturn(post);

        ActualizarPostCommand command = new ActualizarPostCommand(
                "Título actualizado",
                "Descripción actualizada",
                Set.of(10L, 20L)
        );

        actualizarPostService.actualizarPost(
                command, 1L, "usuario@mail.com"
        );

        verify(post).actualizar(
                eq("Título actualizado"),
                eq("Descripción actualizada"),
                argThat(categorias ->
                        categorias.size() == 2 &&
                                categorias.contains(categoria1) &&
                                categorias.contains(categoria2)
                )
        );
    }

    @Test
    void noDebeActualizarPostSiLasCategoriasSonNull() {
        when(usuario.getId()).thenReturn(1L);
        when(autorPost.getId()).thenReturn(1L);
        when(usuario.getRol()).thenReturn(Rol.USER);

        ActualizarPostCommand command = new ActualizarPostCommand(
                "Nuevo título",
                "Nueva descripción",
                null
        );

        assertThrows(OperacionInvalidaException.class, () ->
                actualizarPostService.actualizarPost(
                        command, 1L, "usuario@mail.com"
                )
        );

        verify(postRepositoryPort, never()).actualizarPost(any());
        verifyNoInteractions(categoriaRepositoryPort);
    }

    @Test
    void noDebeActualizarPostSiLasCategoriasEstanVacias() {
        when(usuario.getId()).thenReturn(1L);
        when(autorPost.getId()).thenReturn(1L);
        when(usuario.getRol()).thenReturn(Rol.USER);

        ActualizarPostCommand command = new ActualizarPostCommand(
                "Nuevo título",
                "Nueva descripción",
                Set.of()
        );

        assertThrows(OperacionInvalidaException.class, () ->
                actualizarPostService.actualizarPost(
                        command, 1L, "usuario@mail.com"
                )
        );

        verify(postRepositoryPort, never()).actualizarPost(any());
        verifyNoInteractions(categoriaRepositoryPort);
    }
}
