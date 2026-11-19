package com.cale.demo.infrastructure.adapter.out;

import com.cale.demo.domain.Categoria;
import com.cale.demo.domain.Comentario;
import com.cale.demo.domain.Post;
import com.cale.demo.domain.Usuario;
import com.cale.demo.excepciones.RecursoNoEncontradoException;
import com.cale.demo.infrastructure.adapter.in.web.dto.request.ComentarioRequestDto;
import com.cale.demo.infrastructure.persistence.entity.categoria.CategoriaJPAEntity;
import com.cale.demo.infrastructure.persistence.entity.comentario.ComentarioJPAEntity;
import com.cale.demo.infrastructure.persistence.entity.comentario.SpringDataComentarioRepository;
import com.cale.demo.infrastructure.persistence.entity.post.PostJPAEntity;
import com.cale.demo.infrastructure.persistence.entity.post.SpringDataPostRepository;
import com.cale.demo.infrastructure.persistence.entity.usuario.SpringDataUsuarioRepository;

import com.cale.demo.infrastructure.persistence.entity.usuario.UsuarioJPAEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ComentarioRepositoryAdapterTest {

    @Mock
    private SpringDataComentarioRepository comentarioRepository;

    @Mock
    private SpringDataPostRepository postRepository;

    @Mock
    private SpringDataUsuarioRepository usuarioRepository;

    @InjectMocks
    private ComentarioRepositoryAdapter adapter;

    @Test
    void deberiaEliminarComentarioCorrectamente() {

        when(comentarioRepository.existsById(1L))
                .thenReturn(true);

        adapter.eliminarComentario(1L);

        verify(comentarioRepository).existsById(1L);
        verify(comentarioRepository).deleteById(1L);
    }

    @Test
    void deberiaLanzarExcepcionAlEliminarComentarioInexistente() {

        when(comentarioRepository.existsById(99L))
                .thenReturn(false);

        assertThrows(
                RecursoNoEncontradoException.class,
                () -> adapter.eliminarComentario(99L)
        );

        verify(comentarioRepository).existsById(99L);
        verify(comentarioRepository, never()).deleteById(anyLong());
    }

    @Test
    void deberiaEditarComentarioCorrectamente() {

        UsuarioJPAEntity pedro = new UsuarioJPAEntity();
        pedro.setId(2L);
        pedro.setNombre("Pedro");
        pedro.setApellido("Gomez");
        pedro.setEmail("pedro@mail.com");
        pedro.setPrioridad(10);

        UsuarioJPAEntity juan = new UsuarioJPAEntity();
        juan.setId(1L);
        juan.setNombre("Juan");
        juan.setApellido("Perez");
        juan.setEmail("juan@mail.com");
        juan.setPrioridad(10);

        PostJPAEntity post = new PostJPAEntity();
        post.setId(10L);
        post.setTitulo("Post de Juan");
        post.setDescripcion("Contenido");
        post.setUsuario(juan);
        post.setCategorias(Set.of());

        ComentarioJPAEntity comentarioEntity = new ComentarioJPAEntity();
        comentarioEntity.setId(50L);
        comentarioEntity.setComentario("Comentario original");
        comentarioEntity.setUsuario(pedro);
        comentarioEntity.setPost(post);

        ComentarioRequestDto dto = new ComentarioRequestDto();
        dto.setComentario("Comentario actualizado");

        when(comentarioRepository.existsById(50L)).thenReturn(true);
        when(comentarioRepository.findById(50L))
                .thenReturn(Optional.of(comentarioEntity));
        when(comentarioRepository.save(any(ComentarioJPAEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(usuarioRepository.getReferenceById(2L)).thenReturn(pedro);
        when(postRepository.getReferenceById(10L)).thenReturn(post);

        Comentario resultado = adapter.editarComentario(dto.getComentario(), 50L);

        assertEquals(50L, resultado.getId());
        assertEquals("Comentario actualizado", resultado.getComentario());

        assertEquals(2L, resultado.getUsuario().getId());
        assertEquals("Pedro", resultado.getUsuario().getNombre());

        assertEquals("Post de Juan", resultado.getPost().getTitulo());
        assertEquals(1L, resultado.getPost().getUsuario().getId());

        verify(comentarioRepository).existsById(50L);
        verify(comentarioRepository).findById(50L);
        verify(comentarioRepository).save(comentarioEntity);
        verify(usuarioRepository).getReferenceById(2L);
        verify(postRepository).getReferenceById(10L);
    }

    @Test
    void deberiaLanzarExcepcionAlEditarComentarioInexistente() {

        ComentarioRequestDto dto = new ComentarioRequestDto();
        dto.setComentario("Nuevo texto");

        when(comentarioRepository.existsById(99L))
                .thenReturn(false);

        assertThrows(
                RecursoNoEncontradoException.class,
                () -> adapter.editarComentario(dto.getComentario(), 99L)
        );

        verify(comentarioRepository).existsById(99L);
        verify(comentarioRepository, never()).findById(anyLong());
        verify(comentarioRepository, never()).save(any());
    }

    @Test
    void deberiaObtenerUsuarioDelComentarioCorrectamente() {

        UsuarioJPAEntity usuario = new UsuarioJPAEntity();
        usuario.setId(2L);
        usuario.setNombre("Pedro");
        usuario.setApellido("Gomez");
        usuario.setEmail("pedro@mail.com");
        usuario.setPrioridad(10);

        ComentarioJPAEntity comentario = new ComentarioJPAEntity();
        comentario.setId(50L);
        comentario.setComentario("Excelente publicación");
        comentario.setUsuario(usuario);

        when(comentarioRepository.existsById(50L)).thenReturn(true);
        when(comentarioRepository.findById(50L))
                .thenReturn(Optional.of(comentario));

        Usuario resultado = adapter.obtenerUsuario(50L);

        assertNotNull(resultado);
        assertEquals(2L, resultado.getId());
        assertEquals("Pedro", resultado.getNombre());
        assertEquals("Gomez", resultado.getApellido());
        assertEquals("pedro@mail.com", resultado.getEmail());
        assertEquals(10, resultado.getPrioridad());

        verify(comentarioRepository).existsById(50L);
        verify(comentarioRepository).findById(50L);
    }

    @Test
    void deberiaLanzarExcepcionCuandoComentarioNoExisteAlObtenerUsuario() {

        when(comentarioRepository.existsById(99L)).thenReturn(false);

        assertThrows(
                RecursoNoEncontradoException.class,
                () -> adapter.obtenerUsuario(99L)
        );

        verify(comentarioRepository).existsById(99L);
        verify(comentarioRepository, never()).findById(anyLong());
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
    void deberiaObtenerComentariosDeUnPostCorrectamente() {

        // Usuario propietario del post
        UsuarioJPAEntity juan = new UsuarioJPAEntity();
        juan.setId(1L);
        juan.setNombre("Juan");
        juan.setApellido("Perez");
        juan.setEmail("juan@mail.com");
        juan.setPrioridad(5);

        // Usuarios que escribieron los comentarios
        UsuarioJPAEntity pedro = new UsuarioJPAEntity();
        pedro.setId(2L);
        pedro.setNombre("Pedro");
        pedro.setApellido("Gomez");
        pedro.setEmail("pedro@mail.com");
        pedro.setPrioridad(5);

        UsuarioJPAEntity maria = new UsuarioJPAEntity();
        maria.setId(3L);
        maria.setNombre("Maria");
        maria.setApellido("Lopez");
        maria.setEmail("maria@mail.com");
        maria.setPrioridad(5);

        CategoriaJPAEntity categoria =
                new CategoriaJPAEntity("Tecnologia");
        categoria.setId(4L);

        PostJPAEntity post = new PostJPAEntity();
        post.setId(10L);
        post.setTitulo("Post de Juan");
        post.setDescripcion("Contenido del post");
        post.setUsuario(juan);
        post.setCategorias(Set.of(categoria));

        ComentarioJPAEntity comentarioPedro = new ComentarioJPAEntity();
        comentarioPedro.setId(50L);
        comentarioPedro.setComentario("Comentario de Pedro");
        comentarioPedro.setUsuario(pedro);
        comentarioPedro.setPost(post);

        ComentarioJPAEntity comentarioMaria = new ComentarioJPAEntity();
        comentarioMaria.setId(51L);
        comentarioMaria.setComentario("Comentario de Maria");
        comentarioMaria.setUsuario(maria);
        comentarioMaria.setPost(post);

        when(postRepository.existsById(10L)).thenReturn(true);

        when(comentarioRepository.findByPostId(10L))
                .thenReturn(List.of(comentarioPedro, comentarioMaria));

        // Act
        List<Comentario> resultado =
                adapter.obtenerComentariosPorPostId(10L);

        // Assert
        assertEquals(2, resultado.size());

        assertEquals(50L, resultado.get(0).getId());
        assertEquals("Comentario de Pedro",
                resultado.get(0).getComentario());
        assertEquals("Pedro",
                resultado.get(0).getUsuario().getNombre());

        assertEquals(51L, resultado.get(1).getId());
        assertEquals("Comentario de Maria",
                resultado.get(1).getComentario());
        assertEquals("Maria",
                resultado.get(1).getUsuario().getNombre());

        Post postResultado = resultado.get(0).getPost();

        assertEquals(10L, postResultado.getId());
        assertEquals("Post de Juan", postResultado.getTitulo());
        assertEquals(1L, postResultado.getUsuario().getId());

        assertEquals(1, postResultado.getCategorias().size());

        Categoria categoriaResultado =
                postResultado.getCategorias().iterator().next();

        assertEquals(4L, categoriaResultado.getId());
        assertEquals("Tecnologia", categoriaResultado.getNombre());

        verify(postRepository).existsById(10L);
        verify(comentarioRepository).findByPostId(10L);
    }

    @Test
    void deberiaLanzarExcepcionCuandoElPostNoExisteAlObtenerComentarios() {

        when(postRepository.existsById(99L)).thenReturn(false);

        assertThrows(
                RecursoNoEncontradoException.class,
                () -> adapter.obtenerComentariosPorPostId(99L)
        );

        verify(postRepository).existsById(99L);

        verify(comentarioRepository, never())
                .findByPostId(99L);
    }

    @Test
    void deberiaRetornarListaVaciaCuandoElPostNoTieneComentarios() {

        when(postRepository.existsById(10L)).thenReturn(true);

        when(comentarioRepository.findByPostId(10L))
                .thenReturn(List.of());

        List<Comentario> resultado =
                adapter.obtenerComentariosPorPostId(10L);

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());

        verify(postRepository).existsById(10L);
        verify(comentarioRepository).findByPostId(10L);
    }
}