
package com.cale.demo.application.service.post;

import com.cale.demo.application.pagination.PageQuery;
import com.cale.demo.application.pagination.PageResult;
import com.cale.demo.application.port.out.post.PostRepositoryPort;
import com.cale.demo.domain.Categoria;
import com.cale.demo.domain.Post;
import com.cale.demo.domain.Usuario;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.mockito.Mockito.*;

class ObtenerPostsServiceTest {

    @Test
    void obtenerPostsDebeRetornarPageCorrectamente() {
        PostRepositoryPort postRepositoryPort =
                mock(PostRepositoryPort.class);

        ObtenerPostsService service =
                new ObtenerPostsService(postRepositoryPort);

        Usuario usuario =
                new Usuario(10L, "Usuario", "mail@mail.com", 1, "prueba");

        Categoria categoria = new Categoria("java");
        Set<Categoria> categorias = new HashSet<>();
        categorias.add(categoria);

        Post post = new Post("titulo", "descripción", usuario, categorias);
        post.setId(1L);

        PageQuery pageQuery = new PageQuery(0, 10);

        PageResult<Post> pageResult = new PageResult<>(
                List.of(post),
                0,
                10,
                1L,
                1
        );

        when(postRepositoryPort.findAll(pageQuery))
                .thenReturn(pageResult);

        PageResult<Post> resultado =
                service.obtenerPosts(pageQuery, null, null);

        Assertions.assertEquals(1, resultado.getTotalElements());
        Assertions.assertEquals(1, resultado.getTotalPages());
        Assertions.assertEquals(1L, resultado.getContent().get(0).getId());
        Assertions.assertEquals("titulo", resultado.getContent().get(0).getTitulo());
        Assertions.assertEquals("descripción", resultado.getContent().get(0).getDescripcion());

        verify(postRepositoryPort).findAll(pageQuery);
    }

    @Test
    void obtenerPostsDebeFiltrarPorUsuarioId() {
        PostRepositoryPort postRepositoryPort =
                mock(PostRepositoryPort.class);

        ObtenerPostsService service =
                new ObtenerPostsService(postRepositoryPort);

        PageQuery pageQuery = new PageQuery(0, 10);

        PageResult<Post> pageResult = new PageResult<>(
                List.of(),
                0,
                10,
                0L,
                0
        );

        when(postRepositoryPort.findByUsuarioId(pageQuery, 10L))
                .thenReturn(pageResult);

        Assertions.assertDoesNotThrow(
                () -> service.obtenerPosts(pageQuery, null, 10L)
        );

        verify(postRepositoryPort).findByUsuarioId(pageQuery, 10L);
        verify(postRepositoryPort, never())
                .findByTituloContainingIgnoreCase(any(), anyString());
    }

    @Test
    void obtenerPostsDebeDarPrioridadAlFiltroPorTitulo() {
        PostRepositoryPort postRepositoryPort =
                mock(PostRepositoryPort.class);

        ObtenerPostsService service =
                new ObtenerPostsService(postRepositoryPort);

        Usuario usuario =
                new Usuario(10L, "Usuario", "mail@mail.com", 1, "prueba");

        Categoria categoria = new Categoria("java");
        Set<Categoria> categorias = new HashSet<>();
        categorias.add(categoria);

        Post post = new Post("titulo", "descripción", usuario, categorias);
        post.setId(1L);

        PageQuery pageQuery = new PageQuery(0, 10);

        PageResult<Post> pageResult = new PageResult<>(
                List.of(post),
                0,
                10,
                1L,
                1
        );

        when(postRepositoryPort.findByTituloContainingIgnoreCase(
                pageQuery, "titulo"
        )).thenReturn(pageResult);

        PageResult<Post> resultado =
                service.obtenerPosts(pageQuery, "titulo", 10L);

        Assertions.assertEquals(1, resultado.getTotalElements());

        verify(postRepositoryPort)
                .findByTituloContainingIgnoreCase(pageQuery, "titulo");

        verify(postRepositoryPort, never())
                .findByUsuarioId(any(), anyLong());

        verify(postRepositoryPort, never())
                .findAll(any(PageQuery.class));
    }

    @Test
    void obtenerPostsDebeFiltrarPorId() {
        PostRepositoryPort postRepositoryPort =
                mock(PostRepositoryPort.class);

        ObtenerPostsService service =
                new ObtenerPostsService(postRepositoryPort);

        Usuario usuario =
                new Usuario(10L, "Usuario", "mail@mail.com", 1, "prueba");

        Categoria categoria = new Categoria("java");
        Set<Categoria> categorias = new HashSet<>();
        categorias.add(categoria);

        Post post = new Post("titulo", "descripción", usuario, categorias);
        post.setId(1L);

        when(postRepositoryPort.findPostById(1L))
                .thenReturn(post);

        Post resultado = service.obtenerPostPorID(1L);

        Assertions.assertEquals(1L, resultado.getId());
        Assertions.assertEquals("titulo", resultado.getTitulo());
        Assertions.assertEquals("descripción", resultado.getDescripcion());

        verify(postRepositoryPort).findPostById(1L);
    }
}
