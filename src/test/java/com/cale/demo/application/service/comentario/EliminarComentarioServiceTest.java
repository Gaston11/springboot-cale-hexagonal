
package com.cale.demo.application.service.comentario;

import com.cale.demo.application.port.out.comentario.ComentarioRepositoryPort;
import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.domain.Rol;
import com.cale.demo.domain.Usuario;
import com.cale.demo.application.excepciones.NoAutorizadoException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.mockito.Mockito.*;

class EliminarComentarioServiceTest {

    @Test
    void usuarioPuedeEliminarComentarioPropio() {
        ComentarioRepositoryPort comentarioRepositoryPort =
                mock(ComentarioRepositoryPort.class);
        UsuarioRepositoryPort usuarioRepositoryPort =
                mock(UsuarioRepositoryPort.class);

        EliminarComentarioService service =
                new EliminarComentarioService(
                        comentarioRepositoryPort,
                        usuarioRepositoryPort
                );

        String email = "mail@mail.com";
        Usuario usuario = new Usuario(
                10L, "Usuario", email, 1, "prueba"
        );

        when(usuarioRepositoryPort.obtenerUsuarioPorMail(email))
                .thenReturn(Optional.of(usuario));
        when(comentarioRepositoryPort.obtenerAutorDelComentario(1L))
                .thenReturn(usuario);

        Assertions.assertDoesNotThrow(
                () -> service.eliminarComentario(1L, email)
        );

        verify(comentarioRepositoryPort).eliminarComentario(1L);
    }

    @Test
    void usuarioNoPuedeEliminarComentarioAjeno() {
        ComentarioRepositoryPort comentarioRepositoryPort =
                mock(ComentarioRepositoryPort.class);
        UsuarioRepositoryPort usuarioRepositoryPort =
                mock(UsuarioRepositoryPort.class);

        EliminarComentarioService service =
                new EliminarComentarioService(
                        comentarioRepositoryPort,
                        usuarioRepositoryPort
                );

        Usuario propietario = new Usuario(
                10L, "Usuario", "mail@mail.com", 1, "prueba"
        );
        Usuario usuarioAjeno = new Usuario(
                11L, "Otro", "NUEVO@mail.com", 1, "nuevo"
        );

        when(usuarioRepositoryPort.obtenerUsuarioPorMail("NUEVO@mail.com"))
                .thenReturn(Optional.of(usuarioAjeno));
        when(comentarioRepositoryPort.obtenerAutorDelComentario(1L))
                .thenReturn(propietario);

        Assertions.assertThrows(
                NoAutorizadoException.class,
                () -> service.eliminarComentario(1L, "NUEVO@mail.com")
        );

        verify(comentarioRepositoryPort, never())
                .eliminarComentario(1L);
    }

    @Test
    void adminPuedeEliminarComentarioAjeno() {
        ComentarioRepositoryPort comentarioRepositoryPort =
                mock(ComentarioRepositoryPort.class);
        UsuarioRepositoryPort usuarioRepositoryPort =
                mock(UsuarioRepositoryPort.class);

        EliminarComentarioService service =
                new EliminarComentarioService(
                        comentarioRepositoryPort,
                        usuarioRepositoryPort
                );

        Usuario propietario = new Usuario(
                10L, "Usuario", "mail@mail.com", 1, "prueba"
        );
        Usuario usuarioAdmin = new Usuario(
                11L, "Admin", "admin@mail.com", 1, "admin"
        );
        usuarioAdmin.setRol(Rol.ADMIN);

        when(usuarioRepositoryPort.obtenerUsuarioPorMail("admin@mail.com"))
                .thenReturn(Optional.of(usuarioAdmin));
        when(comentarioRepositoryPort.obtenerAutorDelComentario(1L))
                .thenReturn(propietario);

        Assertions.assertDoesNotThrow(
                () -> service.eliminarComentario(1L, "admin@mail.com")
        );

        verify(comentarioRepositoryPort).eliminarComentario(1L);
    }
}
