
package com.cale.demo.infrastructure.adapter.out;

import com.cale.demo.application.pagination.PageQuery;
import com.cale.demo.application.pagination.PageResult;
import com.cale.demo.domain.Categoria;
import com.cale.demo.domain.Comentario;
import com.cale.demo.domain.Post;
import com.cale.demo.domain.Usuario;
import com.cale.demo.excepciones.RecursoNoEncontradoException;
import com.cale.demo.infrastructure.adapter.in.web.dto.request.ComentarioRequestDto;
import com.cale.demo.infrastructure.persistence.entity.categoria.CategoriaJPAEntity;
import com.cale.demo.infrastructure.persistence.entity.categoria.SpringDataCategoriaRepository;
import com.cale.demo.infrastructure.persistence.entity.comentario.ComentarioJPAEntity;
import com.cale.demo.infrastructure.persistence.entity.comentario.SpringDataComentarioRepository;
import com.cale.demo.infrastructure.persistence.entity.post.PostJPAEntity;
import com.cale.demo.infrastructure.persistence.entity.post.SpringDataPostRepository;
import com.cale.demo.infrastructure.persistence.entity.usuario.SpringDataUsuarioRepository;
import com.cale.demo.infrastructure.persistence.entity.usuario.UsuarioJPAEntity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PostRepositoryAdapterTest {

    @Mock
    private SpringDataPostRepository postRepository;

    @Mock
    private SpringDataUsuarioRepository usuarioRepository;

    @Mock
    private SpringDataCategoriaRepository categoriaRepository;

    @Mock
    private SpringDataComentarioRepository comentarioRepository;

    @InjectMocks
    private PostRepositoryAdapter adapter;

    @Test
    void deberiaCrearPostCorrectamente() {

        // Arrange: preparamos los datos de dominio
        Usuario usuario = new Usuario(
                1L, "Juan", "juan@mail.com", 5, "Perez"
        );

        Categoria categoria = new Categoria(2L, "Tecnologia");

        Post post = new Post(
                "Mi primer post",
                "Contenido del post",
                usuario,
                Set.of(categoria)
        );

        UsuarioJPAEntity usuarioEntity = new UsuarioJPAEntity();
        usuarioEntity.setId(1L);

        CategoriaJPAEntity categoriaEntity =
                new CategoriaJPAEntity("Tecnologia");

        when(usuarioRepository.getReferenceById(1L))
                .thenReturn(usuarioEntity);

        when(categoriaRepository.getReferenceById(2L))
                .thenReturn(categoriaEntity);

        when(postRepository.save(any(PostJPAEntity.class)))
                .thenAnswer(invocation -> {
                    PostJPAEntity entity = invocation.getArgument(0);
                    entity.setId(10L);
                    return entity;
                });

        // Act: ejecutamos el adapter real
        Post resultado = adapter.createPost(post);

        // Assert: comprobamos el resultado
        assertEquals(10L, resultado.getId());

        ArgumentCaptor<PostJPAEntity> captor =
                ArgumentCaptor.forClass(PostJPAEntity.class);

        verify(postRepository).save(captor.capture());

        PostJPAEntity entityGuardada = captor.getValue();

        assertEquals("Mi primer post", entityGuardada.getTitulo());
        assertEquals("Contenido del post", entityGuardada.getDescripcion());
        assertEquals(usuarioEntity, entityGuardada.getUsuario());

        assertEquals(1, entityGuardada.getCategorias().size());

        verify(usuarioRepository).getReferenceById(1L);
        verify(categoriaRepository).getReferenceById(2L);
    }

    @Test
    void deberiaObtenerPostPorIdCorrectamente() {

        // Arrange
        UsuarioJPAEntity usuarioEntity = new UsuarioJPAEntity();
        usuarioEntity.setId(1L);
        usuarioEntity.setNombre("Juan");
        usuarioEntity.setEmail("juan@mail.com");
        usuarioEntity.setPrioridad(5);
        usuarioEntity.setApellido("Perez");

        CategoriaJPAEntity categoriaEntity =
                new CategoriaJPAEntity("Tecnologia");

        PostJPAEntity postEntity = new PostJPAEntity();
        postEntity.setId(10L);
        postEntity.setTitulo("Mi primer post");
        postEntity.setDescripcion("Contenido del post");
        postEntity.setUsuario(usuarioEntity);
        postEntity.setCategorias(Set.of(categoriaEntity));

        when(postRepository.findById(10L))
                .thenReturn(Optional.of(postEntity));

        // Act
        Post resultado = adapter.findPostById(10L);

        // Assert
        assertNotNull(resultado);
        assertEquals(10L, resultado.getId());
        assertEquals("Mi primer post", resultado.getTitulo());
        assertEquals("Contenido del post", resultado.getDescripcion());

        assertEquals(1L, resultado.getUsuario().getId());
        assertEquals("Juan", resultado.getUsuario().getNombre());

        assertEquals(1, resultado.getCategorias().size());

        Categoria categoria = resultado.getCategorias().iterator().next();

        assertEquals("Tecnologia", categoria.getNombre());

        verify(postRepository).findById(10L);
    }

    @Test
    void deberiaLanzarExcepcionCuandoPostNoExiste() {

        // Arrange
        when(postRepository.findById(99L))
                .thenReturn(Optional.empty());

        // Act y Assert
        assertThrows(
                RecursoNoEncontradoException.class,
                () -> adapter.findPostById(99L)
        );

        verify(postRepository).findById(99L);
    }


    @Test
    void deberiaObtenerTodosLosPostsCorrectamente() {

        // Arrange
        UsuarioJPAEntity usuarioEntity = new UsuarioJPAEntity();
        usuarioEntity.setId(1L);
        usuarioEntity.setNombre("Juan");
        usuarioEntity.setEmail("juan@mail.com");
        usuarioEntity.setPrioridad(5);
        usuarioEntity.setApellido("Perez");

        CategoriaJPAEntity categoriaEntity =
                new CategoriaJPAEntity("Tecnologia");

        PostJPAEntity postEntity = new PostJPAEntity();
        postEntity.setId(10L);
        postEntity.setTitulo("Mi primer post");
        postEntity.setDescripcion("Contenido del post");
        postEntity.setUsuario(usuarioEntity);
        postEntity.setCategorias(Set.of(categoriaEntity));

        PageQuery pageQuery = new PageQuery(0, 10);

        Pageable pageable = PageRequest.of(0, 10);

        Page<PostJPAEntity> paginaJPA =
                new PageImpl<>(List.of(postEntity), pageable, 1);

        when(postRepository.findAll(pageable))
                .thenReturn(paginaJPA);

        // Act
        PageResult<Post> resultado = adapter.findAll(pageQuery);

        // Assert
        assertEquals(1, resultado.getTotalElements());
        assertEquals(0, resultado.getPage());
        assertEquals(10, resultado.getSize());
        assertEquals(1, resultado.getTotalPages());

        assertEquals(1, resultado.getContent().size());

        Post post = resultado.getContent().get(0);

        assertEquals(10L, post.getId());
        assertEquals("Mi primer post", post.getTitulo());
        assertEquals("Contenido del post", post.getDescripcion());
        assertEquals(1L, post.getUsuario().getId());
        assertEquals("Juan", post.getUsuario().getNombre());

        assertEquals(1, post.getCategorias().size());

        Categoria categoria = post.getCategorias().iterator().next();
        assertEquals("Tecnologia", categoria.getNombre());

        verify(postRepository).findAll(pageable);
    }


    @Test
    void deberiaEliminarPostCorrectamente() {

        // Arrange
        when(postRepository.existsById(10L)).thenReturn(true);

        // Act
        adapter.eliminarPost(10L);

        // Assert
        verify(postRepository).existsById(10L);
        verify(postRepository).deleteById(10L);
    }

    @Test
    void deberiaLanzarExcepcionAlEliminarPostInexistente() {

        // Arrange
        when(postRepository.existsById(99L)).thenReturn(false);

        // Act y Assert
        assertThrows(
                RecursoNoEncontradoException.class,
                () -> adapter.eliminarPost(99L)
        );

        verify(postRepository).existsById(99L);
        verify(postRepository, never()).deleteById(anyLong());
    }

    @Test
    void deberiaActualizarPostCorrectamente() {
        Usuario usuario = new Usuario(
                1L, "Juan", "juan@mail.com", 5, "Perez"
        );

        Categoria categoriaNueva = new Categoria(3L, "Spring Boot");

        Post post = new Post(
                "Titulo actualizado",
                "Descripcion actualizada",
                usuario,
                Set.of(categoriaNueva)
        );
        post.setId(10L);

        UsuarioJPAEntity usuarioEntity = new UsuarioJPAEntity();
        usuarioEntity.setId(1L);

        CategoriaJPAEntity categoriaEntity =
                new CategoriaJPAEntity("Spring Boot");

        PostJPAEntity postGuardado = new PostJPAEntity();
        postGuardado.setId(10L);
        postGuardado.setTitulo("Titulo actualizado");
        postGuardado.setDescripcion("Descripcion actualizada");
        postGuardado.setUsuario(usuarioEntity);
        postGuardado.setCategorias(Set.of(categoriaEntity));

        when(usuarioRepository.getReferenceById(1L))
                .thenReturn(usuarioEntity);

        when(categoriaRepository.getReferenceById(3L))
                .thenReturn(categoriaEntity);

        when(postRepository.save(any(PostJPAEntity.class)))
                .thenReturn(postGuardado);

        Post resultado = adapter.actualizarPost(post);

        ArgumentCaptor<PostJPAEntity> captor =
                ArgumentCaptor.forClass(PostJPAEntity.class);

        verify(postRepository).save(captor.capture());

        PostJPAEntity entityGuardada = captor.getValue();

        assertEquals("Titulo actualizado", entityGuardada.getTitulo());
        assertEquals("Descripcion actualizada", entityGuardada.getDescripcion());
        assertEquals(1L, entityGuardada.getUsuario().getId());
        assertEquals(1, entityGuardada.getCategorias().size());
        assertEquals("Spring Boot",
                entityGuardada.getCategorias().iterator().next().getNombre());

        assertEquals(10L, resultado.getId());
    }

    @Test
    void deberiaCrearComentarioConElUsuarioQueLoEscribio() {
        // Usuario autor del post: Juan
        UsuarioJPAEntity juan = new UsuarioJPAEntity();
        juan.setId(1L);
        juan.setNombre("Juan");
        juan.setEmail("juan@mail.com");
        juan.setPrioridad(5);
        juan.setApellido("Perez");

        // Usuario que escribe el comentario: Pedro
        UsuarioJPAEntity pedro = new UsuarioJPAEntity();
        pedro.setId(2L);
        pedro.setNombre("Pedro");
        pedro.setEmail("pedro@mail.com");
        pedro.setPrioridad(5);
        pedro.setApellido("Gomez");

        PostJPAEntity postEntity = new PostJPAEntity();
        postEntity.setId(10L);
        postEntity.setTitulo("Post de Juan");
        postEntity.setDescripcion("Contenido del post");
        postEntity.setUsuario(juan);
        postEntity.setCategorias(Set.of());

        //ComentarioRequestDto dto = new ComentarioRequestDto();
        //dto.setComentario("Excelente publicación");

        ComentarioJPAEntity comentarioGuardado = new ComentarioJPAEntity();
        comentarioGuardado.setId(50L);
        comentarioGuardado.setComentario("Excelente publicación");
        comentarioGuardado.setPost(postEntity);
        comentarioGuardado.setUsuario(pedro);

        when(postRepository.getReferenceById(10L)).thenReturn(postEntity);
        when(usuarioRepository.getReferenceById(2L)).thenReturn(pedro);

        when(comentarioRepository.save(any(ComentarioJPAEntity.class)))
                .thenAnswer(invocation -> {
                    ComentarioJPAEntity comentario = invocation.getArgument(0);
                    comentario.setId(50L);
                    return comentario;
                });

        Comentario resultado = adapter.crearComentario(
                10L,
                "Excelente publicación",
                new Usuario(2L, "Pedro", "pedro@mail.com", 5, "Gomez")
        );

        ArgumentCaptor<ComentarioJPAEntity> captor =
                ArgumentCaptor.forClass(ComentarioJPAEntity.class);

        verify(comentarioRepository).save(captor.capture());

        ComentarioJPAEntity comentarioGuardadoEnBD = captor.getValue();

        assertEquals("Excelente publicación",
                comentarioGuardadoEnBD.getComentario());

        assertEquals(2L,
                comentarioGuardadoEnBD.getUsuario().getId());

        assertEquals(50L, resultado.getId());
        assertEquals(2L, resultado.getUsuario().getId());
    }

    @Test
    void deberiaObtenerComentariosConSusUsuariosCorrectos() {
        UsuarioJPAEntity juan = new UsuarioJPAEntity();
        juan.setId(1L);
        juan.setNombre("Juan");
        juan.setEmail("juan@mail.com");
        juan.setPrioridad(5);
        juan.setApellido("Perez");

        UsuarioJPAEntity pedro = new UsuarioJPAEntity();
        pedro.setId(2L);
        pedro.setNombre("Pedro");
        pedro.setEmail("pedro@mail.com");
        pedro.setPrioridad(5);
        pedro.setApellido("Gomez");

        UsuarioJPAEntity maria = new UsuarioJPAEntity();
        maria.setId(3L);
        maria.setNombre("Maria");
        maria.setEmail("maria@mail.com");
        maria.setPrioridad(5);
        maria.setApellido("Lopez");

        PostJPAEntity postEntity = new PostJPAEntity();
        postEntity.setId(10L);
        postEntity.setTitulo("Post de Juan");
        postEntity.setDescripcion("Contenido del post");
        postEntity.setUsuario(juan);
        postEntity.setCategorias(Set.of());

        ComentarioJPAEntity comentarioPedro = new ComentarioJPAEntity();
        comentarioPedro.setId(50L);
        comentarioPedro.setComentario("Comentario de Pedro");
        comentarioPedro.setUsuario(pedro);
        comentarioPedro.setPost(postEntity);

        ComentarioJPAEntity comentarioMaria = new ComentarioJPAEntity();
        comentarioMaria.setId(51L);
        comentarioMaria.setComentario("Comentario de Maria");
        comentarioMaria.setUsuario(maria);
        comentarioMaria.setPost(postEntity);

        when(postRepository.existsById(10L)).thenReturn(true);
        when(postRepository.getReferenceById(10L)).thenReturn(postEntity);
        when(comentarioRepository.findByPostId(10L))
                .thenReturn(List.of(comentarioPedro, comentarioMaria));

        List<Comentario> resultado = adapter.obtenerComentarios(10L);

        assertEquals(2, resultado.size());

        assertEquals("Pedro", resultado.get(0).getUsuario().getNombre());
        assertEquals("Maria", resultado.get(1).getUsuario().getNombre());

        assertEquals("Comentario de Pedro", resultado.get(0).getComentario());
        assertEquals("Comentario de Maria", resultado.get(1).getComentario());

        assertEquals("Post de Juan", resultado.get(0).getPost().getTitulo());

        verify(postRepository).existsById(10L);
        verify(postRepository).getReferenceById(10L);
        verify(comentarioRepository).findByPostId(10L);
    }

    @Test
    void deberiaLanzarExcepcionCuandoElPostNoExisteAlObtenerComentarios() {
        when(postRepository.existsById(99L)).thenReturn(false);

        assertThrows(
                RecursoNoEncontradoException.class,
                () -> adapter.obtenerComentarios(99L)
        );

        verify(postRepository).existsById(99L);
        verify(postRepository, never()).getReferenceById(99L);
        verify(comentarioRepository, never()).findByPostId(99L);
    }

    @Test
    void deberiaBuscarPostsPorTituloIgnorandoMayusculas() {

        UsuarioJPAEntity usuario = new UsuarioJPAEntity();
        usuario.setId(1L);
        usuario.setNombre("Juan");
        usuario.setEmail("juan@mail.com");
        usuario.setPrioridad(5);
        usuario.setApellido("Perez");

        PostJPAEntity postEntity = new PostJPAEntity();
        postEntity.setId(10L);
        postEntity.setTitulo("Spring Boot con Java");
        postEntity.setDescripcion("Contenido");
        postEntity.setUsuario(usuario);
        postEntity.setCategorias(Set.of());

        PageQuery pageQuery = new PageQuery(0, 10);

        Pageable pageable = PageRequest.of(0, 10);

        Page<PostJPAEntity> paginaJPA =
                new PageImpl<>(List.of(postEntity), pageable, 1);

        when(postRepository.findByTituloContainingIgnoreCase(
                "SPRING", pageable)).thenReturn(paginaJPA);

        PageResult<Post> resultado =
                adapter.findByTituloContainingIgnoreCase(pageQuery, "SPRING");

        assertEquals(1, resultado.getTotalElements());
        assertEquals(10L, resultado.getContent().get(0).getId());
        assertEquals("Spring Boot con Java",
                resultado.getContent().get(0).getTitulo());

        verify(postRepository).findByTituloContainingIgnoreCase("SPRING", pageable);
    }

    @Test
    void deberiaBuscarPostsPorUsuarioId() {

        UsuarioJPAEntity usuario = new UsuarioJPAEntity();
        usuario.setId(2L);
        usuario.setNombre("Pedro");
        usuario.setEmail("pedro@mail.com");
        usuario.setPrioridad(5);
        usuario.setApellido("Gomez");

        PostJPAEntity postEntity = new PostJPAEntity();
        postEntity.setId(20L);
        postEntity.setTitulo("Mi publicación");
        postEntity.setDescripcion("Contenido");
        postEntity.setUsuario(usuario);
        postEntity.setCategorias(Set.of());

        PageQuery pageQuery = new PageQuery(0, 10);

        Pageable pageable = PageRequest.of(0, 10);

        Page<PostJPAEntity> paginaJPA =
                new PageImpl<>(List.of(postEntity), pageable, 1);

        when(postRepository.findByUsuarioId(2L, pageable))
                .thenReturn(paginaJPA);

        PageResult<Post> resultado = adapter.findByUsuarioId(pageQuery, 2L);

        assertEquals(1, resultado.getTotalElements());
        assertEquals(20L, resultado.getContent().get(0).getId());
        assertEquals("Mi publicación",
                resultado.getContent().get(0).getTitulo());
        assertEquals(2L,
                resultado.getContent().get(0).getUsuario().getId());

        verify(postRepository).findByUsuarioId(2L, pageable);
    }

}
