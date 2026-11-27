
package com.cale.demo.application.service.post;

import com.cale.demo.application.port.in.post.CrearPostCommand;
import com.cale.demo.application.port.out.categoria.CategoriaRepositoryPort;
import com.cale.demo.application.port.out.post.PostRepositoryPort;
import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.domain.Categoria;
import com.cale.demo.domain.Post;
import com.cale.demo.domain.Usuario;
import com.cale.demo.application.excepciones.OperacionInvalidaException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.mockito.Mockito.*;

class CrearPostServiceTest {

    @Test
    void crearPost() {
        PostRepositoryPort postRepositoryPort =
                mock(PostRepositoryPort.class);
        CategoriaRepositoryPort categoriaRepositoryPort =
                mock(CategoriaRepositoryPort.class);
        UsuarioRepositoryPort usuarioRepositoryPort =
                mock(UsuarioRepositoryPort.class);

        CrearPostService service = new CrearPostService(
                postRepositoryPort,
                usuarioRepositoryPort,
                categoriaRepositoryPort
        );

        Set<Long> categoriasIds = new HashSet<>();
        categoriasIds.add(1L);

        CrearPostCommand command =
                new CrearPostCommand("test", "Test Test", categoriasIds);

        Categoria categoria = new Categoria("java");
        Set<Categoria> categorias = new HashSet<>();
        categorias.add(categoria);

        Usuario usuario =
                new Usuario(10L, "Gas", "mail@mail.com", 1, "prueba");

        Post post = new Post(
                command.getTitulo(),
                command.getDescripcion(),
                usuario,
                categorias
        );
        post.setId(9L);

        when(categoriaRepositoryPort.buscarPorId(1L))
                .thenReturn(Optional.of(categoria));
        when(usuarioRepositoryPort.obtenerUsuarioPorMail("mail@mail.com"))
                .thenReturn(Optional.of(usuario));
        when(postRepositoryPort.createPost(any(Post.class)))
                .thenReturn(post);

        Post resultado = service.createPost(command, "mail@mail.com");

        Assertions.assertEquals(command.getTitulo(), resultado.getTitulo());
        Assertions.assertEquals(command.getDescripcion(), resultado.getDescripcion());
        Assertions.assertEquals(usuario.getNombre(), resultado.getUsuario().getNombre());
        Assertions.assertEquals("mail@mail.com", resultado.getUsuario().getEmail());
        Assertions.assertEquals(9L, resultado.getId());

        verify(postRepositoryPort).createPost(any(Post.class));
    }

    @Test
    void crearPostDebeLanzarExcepcionSiCategoriasSonNull() {
        PostRepositoryPort postRepositoryPort =
                mock(PostRepositoryPort.class);
        CategoriaRepositoryPort categoriaRepositoryPort =
                mock(CategoriaRepositoryPort.class);
        UsuarioRepositoryPort usuarioRepositoryPort =
                mock(UsuarioRepositoryPort.class);

        CrearPostService service = new CrearPostService(
                postRepositoryPort,
                usuarioRepositoryPort,
                categoriaRepositoryPort
        );

        CrearPostCommand command =
                new CrearPostCommand("test", "Test Test", null);

        Usuario usuario =
                new Usuario(10L, "Gas", "mail@mail.com", 1, "prueba");

        when(usuarioRepositoryPort.obtenerUsuarioPorMail("mail@mail.com"))
                .thenReturn(Optional.of(usuario));

        Assertions.assertThrows(
                OperacionInvalidaException.class,
                () -> service.createPost(command, "mail@mail.com")
        );

        verify(postRepositoryPort, never()).createPost(any(Post.class));
    }

    @Test
    void crearPostDebeLanzarExcepcionSiCategoriasEstanVacias() {
        PostRepositoryPort postRepositoryPort =
                mock(PostRepositoryPort.class);
        CategoriaRepositoryPort categoriaRepositoryPort =
                mock(CategoriaRepositoryPort.class);
        UsuarioRepositoryPort usuarioRepositoryPort =
                mock(UsuarioRepositoryPort.class);

        CrearPostService service = new CrearPostService(
                postRepositoryPort,
                usuarioRepositoryPort,
                categoriaRepositoryPort
        );

        CrearPostCommand command =
                new CrearPostCommand("test", "Test Test", new HashSet<>());

        Usuario usuario =
                new Usuario(10L, "Gas", "mail@mail.com", 1, "prueba");

        when(usuarioRepositoryPort.obtenerUsuarioPorMail("mail@mail.com"))
                .thenReturn(Optional.of(usuario));

        Assertions.assertThrows(
                OperacionInvalidaException.class,
                () -> service.createPost(command, "mail@mail.com")
        );

        verify(postRepositoryPort, never()).createPost(any(Post.class));
    }
}
