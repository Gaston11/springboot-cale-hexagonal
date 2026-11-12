
package com.cale.demo.domain;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class DomainModelsTest {

    @Test
    void categoriaConstructorConIdYNombre() {

        Categoria categoria = new Categoria(1L, "Java");

        assertEquals(1L, categoria.getId());
        assertEquals("Java", categoria.getNombre());
    }

    @Test
    void categoriaConstructorSoloConNombre() {

        Categoria categoria = new Categoria("Spring");

        assertNull(categoria.getId());
        assertEquals("Spring", categoria.getNombre());
    }

    @Test
    void categoriaSetters() {

        Categoria categoria = new Categoria("Java");

        categoria.setId(10L);
        categoria.setNombre("Spring Boot");

        assertEquals(10L, categoria.getId());
        assertEquals("Spring Boot", categoria.getNombre());
    }

    @Test
    void comentarioConstructorYSetters() {

        Usuario usuario = new Usuario(
                1L, "Pedro", "pedro@email.com", 10, "Gomez"
        );

        Post post = new Post(
                "Mi post", "Descripción", usuario, Set.of()
        );

        Comentario comentario = new Comentario(
                1L, "Buen post", usuario, post
        );

        assertEquals(1L, comentario.getId());
        assertEquals("Buen post", comentario.getComentario());
        assertEquals(usuario, comentario.getUsuario());
        assertEquals(post, comentario.getPost());

        Usuario otroUsuario = new Usuario(
                2L, "Maria", "maria@email.com", 5, "Perez"
        );

        Post otroPost = new Post(
                "Otro post", "Otra descripción", otroUsuario, Set.of()
        );

        comentario.setId(2L);
        comentario.setComentario("Comentario actualizado");
        comentario.setUsuario(otroUsuario);
        comentario.setPost(otroPost);

        assertEquals(2L, comentario.getId());
        assertEquals("Comentario actualizado", comentario.getComentario());
        assertEquals(otroUsuario, comentario.getUsuario());
        assertEquals(otroPost, comentario.getPost());
    }

    @Test
    void postConstructorYSetters() {

        Usuario usuario = new Usuario(
                1L, "Pedro", "pedro@email.com", 10, "Gomez"
        );

        Categoria java = new Categoria(1L, "Java");
        Categoria spring = new Categoria(2L, "Spring");

        Set<Categoria> categorias = Set.of(java, spring);

        Post post = new Post(
                "Introducción a Java",
                "Contenido del post",
                usuario,
                categorias
        );

        assertEquals("Introducción a Java", post.getTitulo());
        assertEquals("Contenido del post", post.getDescripcion());
        assertEquals(usuario, post.getUsuario());
        assertEquals(categorias, post.getCategorias());
        assertNull(post.getId());

        Usuario otroUsuario = new Usuario(
                2L, "Maria", "maria@email.com", 5, "Perez"
        );

        Set<Categoria> otrasCategorias = Set.of(
                new Categoria(3L, "Backend")
        );

        post.setId(100L);
        post.setTitulo("Nuevo título");
        post.setDescripcion("Nueva descripción");
        post.setUsuario(otroUsuario);
        post.setCategorias(otrasCategorias);

        assertEquals(100L, post.getId());
        assertEquals("Nuevo título", post.getTitulo());
        assertEquals("Nueva descripción", post.getDescripcion());
        assertEquals(otroUsuario, post.getUsuario());
        assertEquals(otrasCategorias, post.getCategorias());
    }

    @Test
    void usuarioConstructorYSetters() {

        Usuario usuario = new Usuario(
                1L, "Pedro", "pedro@email.com", 10, "Gomez"
        );

        assertEquals(1L, usuario.getId());
        assertEquals("Pedro", usuario.getNombre());
        assertEquals("pedro@email.com", usuario.getEmail());
        assertEquals(10, usuario.getPrioridad());
        assertEquals("Gomez", usuario.getApellido());

        usuario.setId(2L);
        usuario.setNombre("Maria");
        usuario.setEmail("maria@email.com");
        usuario.setPrioridad(5);
        usuario.setApellido("Perez");
        usuario.setPassword("123456");
        usuario.setRol(Rol.ADMIN);

        Post post = new Post(
                "Post de prueba", "Descripción", usuario, Set.of()
        );

        usuario.setPosts(List.of(post));

        assertEquals(2L, usuario.getId());
        assertEquals("Maria", usuario.getNombre());
        assertEquals("maria@email.com", usuario.getEmail());
        assertEquals(5, usuario.getPrioridad());
        assertEquals("Perez", usuario.getApellido());
        assertEquals("123456", usuario.getPassword());
        assertEquals(Rol.ADMIN, usuario.getRol());
        assertEquals(List.of(post), usuario.getPosts());
    }

    @Test
    void rolContieneLosValoresEsperados() {

        assertEquals(2, Rol.values().length);
        assertEquals(Rol.USER, Rol.valueOf("USER"));
        assertEquals(Rol.ADMIN, Rol.valueOf("ADMIN"));
    }
}
