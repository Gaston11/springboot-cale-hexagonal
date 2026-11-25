
package com.cale.demo.application.service.comentario;

import com.cale.demo.application.port.out.comentario.ComentarioRepositoryPort;
import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.domain.Categoria;
import com.cale.demo.domain.Comentario;
import com.cale.demo.domain.Post;
import com.cale.demo.domain.Rol;
import com.cale.demo.domain.Usuario;
import com.cale.demo.application.excepciones.NoAutorizadoException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.Optional;

import static org.mockito.Mockito.*;

class ActualizarComentarioServiceTest {

    @Test
    void usuarioPuedeEditarComentarioPropio() {
        ComentarioRepositoryPort comentarioRepositoryPort =
                mock(ComentarioRepositoryPort.class);
        UsuarioRepositoryPort usuarioRepositoryPort =
                mock(UsuarioRepositoryPort.class);

        ActualizarComentarioService service =
                new ActualizarComentarioService(
                        comentarioRepositoryPort,
                        usuarioRepositoryPort
                );

        String email = "mail@mail.com";
        String textoActualizado = "Comentario Actualizado";

        Usuario usuario = new Usuario(
                10L, "Usuario", email, 1, "prueba"
        );

        Categoria categoria = new Categoria("java");
        Post post = new Post(
                "titulo",
                "descripción",
                usuario,
                Set.of(categoria)
        );

        Comentario comentario = new Comentario(
                1L,
                textoActualizado,
                usuario,
                post
        );

        when(usuarioRepositoryPort.obtenerUsuarioPorMail(email))
                .thenReturn(Optional.of(usuario));
        when(comentarioRepositoryPort.obtenerAutorDelComentario(1L))
                .thenReturn(usuario);
        when(comentarioRepositoryPort.editarComentario(textoActualizado, 1L))
                .thenReturn(comentario);

        Comentario resultado =
                service.editarComentario(1L, textoActualizado, email);

        Assertions.assertEquals(textoActualizado, resultado.getComentario());
        Assertions.assertEquals(usuario, resultado.getUsuario());

        verify(comentarioRepositoryPort)
                .editarComentario(textoActualizado, 1L);
    }

    @Test
    void usuarioNoPuedeEditarComentarioAjeno() {
        ComentarioRepositoryPort comentarioRepositoryPort =
                mock(ComentarioRepositoryPort.class);
        UsuarioRepositoryPort usuarioRepositoryPort =
                mock(UsuarioRepositoryPort.class);

        ActualizarComentarioService service =
                new ActualizarComentarioService(
                        comentarioRepositoryPort,
                        usuarioRepositoryPort
                );

        Usuario propietario = new Usuario(
                10L, "Usuario", "mail@mail.com", 1, "prueba"
        );
        Usuario usuarioAjeno = new Usuario(
                20L, "Ajeno", "AJENO@mail.com", 1, "otro"
        );

        String textoActualizado = "Comentario Actualizado";

        when(usuarioRepositoryPort.obtenerUsuarioPorMail("AJENO@mail.com"))
                .thenReturn(Optional.of(usuarioAjeno));
        when(comentarioRepositoryPort.obtenerAutorDelComentario(1L))
                .thenReturn(propietario);

        Assertions.assertThrows(
                NoAutorizadoException.class,
                () -> service.editarComentario(
                        1L,
                        textoActualizado,
                        "AJENO@mail.com"
                )
        );

        verify(comentarioRepositoryPort, never())
                .editarComentario(textoActualizado, 1L);
    }

    @Test
    void adminPuedeEditarComentarioAjeno() {
        ComentarioRepositoryPort comentarioRepositoryPort =
                mock(ComentarioRepositoryPort.class);
        UsuarioRepositoryPort usuarioRepositoryPort =
                mock(UsuarioRepositoryPort.class);

        ActualizarComentarioService service =
                new ActualizarComentarioService(
                        comentarioRepositoryPort,
                        usuarioRepositoryPort
                );

        Usuario propietario = new Usuario(
                10L, "Usuario", "mail@mail.com", 1, "prueba"
        );

        Usuario usuarioAdmin = new Usuario(
                11L, "Admin", "ADMIN@mail.com", 1, "admin"
        );
        usuarioAdmin.setRol(Rol.ADMIN);

        String textoActualizado = "Comentario Actualizado";

        Categoria categoria = new Categoria("java");
        Post post = new Post(
                "titulo",
                "descripción",
                propietario,
                Set.of(categoria)
        );

        Comentario comentario = new Comentario(
                1L,
                textoActualizado,
                propietario,
                post
        );

        when(usuarioRepositoryPort.obtenerUsuarioPorMail("ADMIN@mail.com"))
                .thenReturn(Optional.of(usuarioAdmin));
        when(comentarioRepositoryPort.obtenerAutorDelComentario(1L))
                .thenReturn(propietario);
        when(comentarioRepositoryPort.editarComentario(textoActualizado, 1L))
                .thenReturn(comentario);

        Comentario resultado =
                service.editarComentario(
                        1L,
                        textoActualizado,
                        "ADMIN@mail.com"
                );

        Assertions.assertEquals(textoActualizado, resultado.getComentario());
        Assertions.assertEquals(propietario, resultado.getUsuario());

        verify(comentarioRepositoryPort)
                .editarComentario(textoActualizado, 1L);
    }
}
