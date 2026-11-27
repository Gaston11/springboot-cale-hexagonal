
package com.cale.demo.application.service.post;

import com.cale.demo.application.port.out.post.PostRepositoryPort;
import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.domain.Post;
import com.cale.demo.domain.Rol;
import com.cale.demo.domain.Usuario;
import com.cale.demo.application.excepciones.NoAutorizadoException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EliminarPostServiceTest {

    @Mock
    private PostRepositoryPort postRepositoryPort;

    @Mock
    private UsuarioRepositoryPort usuarioRepositoryPort;

    @Mock
    private Usuario usuario;

    @Mock
    private Usuario autorPost;

    @Mock
    private Post post;

    @InjectMocks
    private EliminarPostService eliminarPostService;

    @BeforeEach
    void setUp() {
        when(usuarioRepositoryPort.obtenerUsuarioPorMail("usuario@mail.com"))
                .thenReturn(Optional.of(usuario));

        when(postRepositoryPort.findPostById(1L))
                .thenReturn(post);

        when(post.getUsuario()).thenReturn(autorPost);
    }

    @Test
    void usuarioPuedeEliminarSuPropioPost() {
        when(usuario.getId()).thenReturn(1L);
        when(autorPost.getId()).thenReturn(1L);

        assertDoesNotThrow(() ->
                eliminarPostService.eliminarPost(1L, "usuario@mail.com")
        );

        verify(postRepositoryPort).eliminarPost(1L);
    }

    @Test
    void usuarioNoPuedeEliminarPostDeOtroUsuario() {
        when(usuario.getId()).thenReturn(1L);
        when(autorPost.getId()).thenReturn(2L);
        when(usuario.getRol()).thenReturn(Rol.USER);

        assertThrows(NoAutorizadoException.class, () ->
                eliminarPostService.eliminarPost(1L, "usuario@mail.com")
        );

        verify(postRepositoryPort, never()).eliminarPost(anyLong());
    }

    @Test
    void adminPuedeEliminarPostDeOtroUsuario() {
        when(usuario.getId()).thenReturn(1L);
        when(autorPost.getId()).thenReturn(2L);
        when(usuario.getRol()).thenReturn(Rol.ADMIN);

        assertDoesNotThrow(() ->
                eliminarPostService.eliminarPost(1L, "usuario@mail.com")
        );

        verify(postRepositoryPort).eliminarPost(1L);
    }
}
