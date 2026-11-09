package com.cale.demo.hexagonal.application;

import com.cale.demo.application.port.in.post.CrearPostCommand;
import com.cale.demo.application.port.out.categoria.CategoriaRepositoryPort;
import com.cale.demo.application.port.out.comentario.ComentarioRepositoryPort;
import com.cale.demo.application.port.out.post.PostRepositoryPort;
import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.application.service.post.*;
import com.cale.demo.domain.*;
import com.cale.demo.excepciones.NoAutorizadoException;
import com.cale.demo.excepciones.RecursoNoEncontradoException;
import com.cale.demo.infrastructure.adapter.in.web.dto.request.ComentarioRequestDto;
import com.cale.demo.infrastructure.adapter.in.web.dto.request.PostRequestDto;
import com.cale.demo.infrastructure.adapter.out.PostRepositoryAdapter;
import com.cale.demo.infrastructure.persistence.entity.categoria.SpringDataCategoriaRepository;
import com.cale.demo.infrastructure.persistence.entity.comentario.SpringDataComentarioRepository;
import com.cale.demo.infrastructure.persistence.entity.post.SpringDataPostRepository;
import com.cale.demo.infrastructure.persistence.entity.usuario.SpringDataUsuarioRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.*;

import static org.mockito.Mockito.*;

public class PostServiceTest {

    @Test
    public void crearPost() {

        PostRepositoryPort postRepositoryPort = Mockito.mock(PostRepositoryPort.class);
        CategoriaRepositoryPort categoriaRepositoryPort = Mockito.mock(CategoriaRepositoryPort.class);
        UsuarioRepositoryPort usuarioRepositoryPort = Mockito.mock(UsuarioRepositoryPort.class);
        CrearPostService postService = new CrearPostService(postRepositoryPort,
                usuarioRepositoryPort, categoriaRepositoryPort);

        Set<Long> categoriasId = new HashSet<>();
        categoriasId.add(1L);
        CrearPostCommand crearPostCommand = new CrearPostCommand("test","Test Test",categoriasId);

        Categoria categoria = new Categoria("java");
        Set<Categoria> categorias = new HashSet<>();
        categorias.add(categoria);

        Usuario usuario = new Usuario(10L,"Gas","mail@mail.com",1,"prueba");
        Post post = new Post(crearPostCommand.getTitulo(),crearPostCommand.getDescripcion(),
                usuario,categorias);
        post.setId(9L);

        when(categoriaRepositoryPort.buscarPorId(1L)).thenReturn(Optional.of(categoria));
        when(usuarioRepositoryPort.obtenerUsuarioPorMail("mail@mail.com")).thenReturn(Optional.of(usuario));
        when(postRepositoryPort.createPost(Mockito.any(Post.class))).thenReturn(post);

        Post postResponse = postService.createPost(crearPostCommand,"mail@mail.com");

        Assertions.assertEquals(postResponse.getTitulo(),crearPostCommand.getTitulo());
        Assertions.assertEquals(postResponse.getDescripcion(),crearPostCommand.getDescripcion());
        Assertions.assertEquals(postResponse.getUsuario().getNombre(),usuario.getNombre());
        Assertions.assertEquals("mail@mail.com",usuario.getEmail());
        Assertions.assertEquals(9L, postResponse.getId());
    }

    @Test
    public void obtenerPostsDebeRetornarPageCorrectamente() {
        PostRepositoryPort postRepositoryPort = Mockito.mock(PostRepositoryPort.class);
        ObtenerPostsService postService = new ObtenerPostsService(postRepositoryPort);

        Usuario usuario = new Usuario(10L,"Usuario","mail@mail.com",1,"prueba");
        Categoria categoria = new Categoria("java");
        Set<Categoria> categorias = new HashSet<>();
        categorias.add(categoria);

        Post post = new Post("titulo","descripción",usuario,categorias);
        post.setId(1L);

        Pageable pageable = PageRequest.of(0, 1);

        Page<Post> pagina =
                new PageImpl<>(List.of(post), pageable, 1);

        when(postRepositoryPort.findAll(pageable)).thenReturn(pagina);
        Page<Post> resultado =
                postService.obtenerPosts(pageable, null, null);

        Assertions.assertEquals(1, resultado.getTotalElements());
        Assertions.assertEquals(1, resultado.getTotalPages());

        Assertions.assertEquals(1L, resultado.iterator().next().getId());
        Assertions.assertEquals("titulo", resultado.iterator().next().getTitulo());
        Assertions.assertEquals("descripción", resultado.iterator().next().getDescripcion());

        verify(postRepositoryPort).findAll(pageable);

    }

    @Test
    void obtenerPostsDebeFiltrarPorUsuarioId() {
        PostRepositoryPort postRepositoryPort = Mockito.mock(PostRepositoryPort.class);
        ObtenerPostsService postService = new ObtenerPostsService(postRepositoryPort);

        Usuario usuario = new Usuario(10L,"Usuario","mail@mail.com",1,"prueba");
        Categoria categoria = new Categoria("java");
        Set<Categoria> categorias = new HashSet<>();
        categorias.add(categoria);

        Post post = new Post("titulo","descripción",usuario,categorias);
        post.setId(1L);

        Pageable pageable = PageRequest.of(0, 1);

        Page<Post> pagina =
                new PageImpl<>(List.of(post), pageable, 1);

        when(postRepositoryPort.findByUsuarioId(pageable, 10L))
                .thenReturn(pagina);

        Assertions.assertDoesNotThrow(
                () -> postService.obtenerPosts(pageable, null, 10L)
        );

        verify(postRepositoryPort).findByUsuarioId(pageable, 10L);
        verify(postRepositoryPort, never()).findByTituloContainingIgnoreCase(any(Pageable.class), anyString());
    }

    @Test
    void obtenerPostsDebeDarPrioridadAlFiltroPorTitulo() {
        PostRepositoryPort postRepositoryPort = Mockito.mock(PostRepositoryPort.class);
        ObtenerPostsService postService = new ObtenerPostsService(postRepositoryPort);

        Pageable pageable = PageRequest.of(0, 1);

        Usuario usuario = new Usuario(10L,"Usuario","mail@mail.com",1,"prueba");
        Categoria categoria = new Categoria("java");
        Set<Categoria> categorias = new HashSet<>();
        categorias.add(categoria);

        Post post = new Post("titulo","descripción",usuario,categorias);
        post.setId(1L);

        Page<Post> pagina =
                new PageImpl<>(List.of(post), pageable, 1);

        when(postRepositoryPort.findByTituloContainingIgnoreCase(pageable, "titulo"))
                .thenReturn(pagina);

        Page<Post> resultado =
                postService.obtenerPosts(pageable, "titulo", 10L);

        Assertions.assertEquals(1, resultado.getTotalElements());

        verify(postRepositoryPort)
                .findByTituloContainingIgnoreCase(pageable, "titulo");

        verify(postRepositoryPort, never())
                .findByUsuarioId(any(Pageable.class), anyLong());

        verify(postRepositoryPort, never())
                .findAll(any(Pageable.class));
    }

    @Test
    void obtenerPostsDebeFiltrarPorId() {
        PostRepositoryPort postRepositoryPort = Mockito.mock(PostRepositoryPort.class);
        ObtenerPostsService postService = new ObtenerPostsService(postRepositoryPort);

        Usuario usuario = new Usuario(10L,"Usuario","mail@mail.com",1,"prueba");
        Categoria categoria = new Categoria("java");
        Set<Categoria> categorias = new HashSet<>();
        categorias.add(categoria);

        Post post = new Post("titulo","descripción",usuario,categorias);
        post.setId(1L);

        when(postRepositoryPort.findPostById(1L))
                .thenReturn(post);

        Assertions.assertDoesNotThrow(
                () -> postService.obtenerPostPorID(1L)
        );

        verify(postRepositoryPort).findPostById(1L);
        Post resultado = postService.obtenerPostPorID(1L);
        Assertions.assertEquals("titulo",resultado.getTitulo());
        Assertions.assertEquals("descripción",resultado.getDescripcion());

    }

    @Test
    void eliminarPostDebeLanzarExcepcionSiPostNoExiste() {
        SpringDataPostRepository repository =
                Mockito.mock(SpringDataPostRepository.class);
        SpringDataUsuarioRepository usuarioRepository = Mockito.mock(SpringDataUsuarioRepository.class);
        SpringDataCategoriaRepository categoriaRepository = Mockito.mock(SpringDataCategoriaRepository.class);
        SpringDataComentarioRepository comentarioRepository = Mockito.mock(SpringDataComentarioRepository.class);

        PostRepositoryAdapter adapter =
                new PostRepositoryAdapter(repository, usuarioRepository, categoriaRepository, comentarioRepository);

        Mockito.when(repository.existsById(1L))
                .thenReturn(false);

        Assertions.assertThrows(
                RecursoNoEncontradoException.class,
                () -> adapter.eliminarPost(1L)
        );

        Mockito.verify(repository, Mockito.never())
                .deleteById(1L);
    }

    @Test
    void usuarioDebeEliminarPostCorrectamente(){

        PostRepositoryPort postRepositoryPort = Mockito.mock(PostRepositoryPort.class);
        UsuarioRepositoryPort usuarioRepositoryPort = Mockito.mock(UsuarioRepositoryPort.class);
        EliminarPostService postService = new EliminarPostService(postRepositoryPort,usuarioRepositoryPort);

        Usuario usuario = new Usuario(10L,"Usuario","mail@mail.com",1,"prueba");

        Categoria categoria = new Categoria("java");
        Set<Categoria> categorias = new HashSet<>();
        categorias.add(categoria);

        Post post = new Post("titulo","descripción",usuario,categorias);
        post.setId(1L);

        when(usuarioRepositoryPort.obtenerUsuarioPorMail("mail@mail.com")).thenReturn(Optional.of(usuario));
        when(postRepositoryPort.findPostById(1L)).thenReturn(post);

        postService.eliminarPost(1L,"mail@mail.com");
        verify(postRepositoryPort).eliminarPost(1L);

    }

    @Test
    void usuarioNoDebeEliminarPostAjenoCorrectamente(){

        PostRepositoryPort postRepositoryPort = Mockito.mock(PostRepositoryPort.class);
        UsuarioRepositoryPort usuarioRepositoryPort = Mockito.mock(UsuarioRepositoryPort.class);
        EliminarPostService postService = new EliminarPostService(postRepositoryPort,usuarioRepositoryPort);

        Usuario usuario = new Usuario(10L,"Usuario","mail@mail.com",1,"prueba");

        Categoria categoria = new Categoria("java");
        Set<Categoria> categorias = new HashSet<>();
        categorias.add(categoria);

        Post post = new Post("titulo","descripción",usuario,categorias);
        post.setId(1L);

        Usuario usuarioOtro = new Usuario(20L,"UsuarioOtro","otro@mail.com",1,"otro");

        when(usuarioRepositoryPort.obtenerUsuarioPorMail("mail@mail.com")).thenReturn(Optional.of(usuario));
        when(usuarioRepositoryPort.obtenerUsuarioPorMail("OTRO@mail.com")).thenReturn(Optional.of(usuarioOtro));
        when(postRepositoryPort.findPostById(1L)).thenReturn(post);


        Assertions.assertThrows(
                NoAutorizadoException.class,
                () -> postService.eliminarPost(1L,"OTRO@mail.com")
        );

    }

    @Test
    void AdminDebeEliminarPostAjenoCorrectamente(){

        PostRepositoryPort postRepositoryPort = Mockito.mock(PostRepositoryPort.class);
        UsuarioRepositoryPort usuarioRepositoryPort = Mockito.mock(UsuarioRepositoryPort.class);
        EliminarPostService postService = new EliminarPostService(postRepositoryPort,usuarioRepositoryPort);

        Usuario usuario = new Usuario(10L,"Usuario","mail@mail.com",1,"prueba");

        Categoria categoria = new Categoria("java");
        Set<Categoria> categorias = new HashSet<>();
        categorias.add(categoria);

        Post post = new Post("titulo","descripción",usuario,categorias);
        post.setId(1L);

        Usuario usuarioAdmin = new Usuario(20L,"admin","admin@mail.com",1,"admin");
        usuarioAdmin.setRol(Rol.ADMIN);

        when(usuarioRepositoryPort.obtenerUsuarioPorMail("mail@mail.com")).thenReturn(Optional.of(usuario));
        when(usuarioRepositoryPort.obtenerUsuarioPorMail("admin@mail.com")).thenReturn(Optional.of(usuarioAdmin));
        when(postRepositoryPort.findPostById(1L)).thenReturn(post);

        postService.eliminarPost(1L,"admin@mail.com");
        verify(postRepositoryPort).eliminarPost(1L);

    }

    @Test
    void usuarioPuedeActualizarSuPostCorrectamente(){
        PostRepositoryPort postRepositoryPort = Mockito.mock(PostRepositoryPort.class);
        UsuarioRepositoryPort usuarioRepositoryPort = Mockito.mock(UsuarioRepositoryPort.class);
        CategoriaRepositoryPort categoriaRepositoryPort = Mockito.mock(CategoriaRepositoryPort.class);
        ActualizarPostService postService = new ActualizarPostService(postRepositoryPort,usuarioRepositoryPort,
                categoriaRepositoryPort);

        Usuario usuario = new Usuario(10L,"Usuario","mail@mail.com",1,"prueba");

        Categoria categoria = new Categoria("java");
        Categoria categoria2 = new Categoria("python");

        Set<Categoria> categorias = new HashSet<>();
        categorias.add(categoria);

        Post post = new Post("titulo","descripción",usuario,categorias);
        post.setId(1L);

        categorias.add(categoria2);
        Post postActualizado = new Post("titulo Actualizado","descripción Actualizada",usuario,categorias);

        PostRequestDto postRequestDto = new PostRequestDto();
        postRequestDto.setTitulo("titulo Actualizado");
        postRequestDto.setDescripcion("descripción Actualizada");
        Set<Long> categoriasActualizada = new HashSet<>();
        categoriasActualizada.add(1L);
        categoriasActualizada.add(2L);
        postRequestDto.setCategoriaIds(categoriasActualizada);

        when(postRepositoryPort.findPostById(1L)).thenReturn(post);
        when(postRepositoryPort.actualizarPost(post)).thenReturn(postActualizado);
        when(usuarioRepositoryPort.obtenerUsuarioPorMail("mail@mail.com")).thenReturn(Optional.of(usuario));
        when(categoriaRepositoryPort.buscarPorId(1L)).thenReturn(Optional.of(categoria));
        when(categoriaRepositoryPort.buscarPorId(2L)).thenReturn(Optional.of(categoria2));

        Post postResponse = postService.actualizarPost(postRequestDto,1L,"mail@mail.com");

        Assertions.assertEquals("titulo Actualizado", postResponse.getTitulo());
        Assertions.assertEquals("descripción Actualizada", postResponse.getDescripcion());
        Assertions.assertTrue(postResponse.getCategorias().contains(categoria));
        Assertions.assertTrue(postResponse.getCategorias().contains(categoria2));
    }

    @Test
    void usuarioNoPuedeActualizarPostAjeno(){
        PostRepositoryPort postRepositoryPort = Mockito.mock(PostRepositoryPort.class);
        UsuarioRepositoryPort usuarioRepositoryPort = Mockito.mock(UsuarioRepositoryPort.class);
        CategoriaRepositoryPort categoriaRepositoryPort = Mockito.mock(CategoriaRepositoryPort.class);
        ActualizarPostService postService = new ActualizarPostService(postRepositoryPort,usuarioRepositoryPort,
                categoriaRepositoryPort);

        Usuario usuario = new Usuario(10L,"Usuario","mail@mail.com",1,"prueba");
        Usuario usuarioAjeno = new Usuario(20L,"UsuarioAjeno","ajeno@mail.com",1,"ajeno");

        Categoria categoria = new Categoria("java");
        Categoria categoria2 = new Categoria("python");

        Set<Categoria> categorias = new HashSet<>();
        categorias.add(categoria);
        categorias.add(categoria2);

        Post post = new Post("titulo","descripción",usuario,categorias);
        post.setId(1L);

        PostRequestDto postRequestDto = new PostRequestDto();
        postRequestDto.setTitulo("titulo Actualizado");
        postRequestDto.setDescripcion("descripción Actualizada");
        Set<Long> categoriasActualizada = new HashSet<>();
        categoriasActualizada.add(1L);
        postRequestDto.setCategoriaIds(categoriasActualizada);

        when(postRepositoryPort.findPostById(1L)).thenReturn(post);
        when(usuarioRepositoryPort.obtenerUsuarioPorMail("mail@mail.com")).thenReturn(Optional.of(usuario));
        when(usuarioRepositoryPort.obtenerUsuarioPorMail("ajeno@mail.com")).thenReturn(Optional.of(usuarioAjeno));
        when(categoriaRepositoryPort.buscarPorId(1L)).thenReturn(Optional.of(categoria));
        when(categoriaRepositoryPort.buscarPorId(2L)).thenReturn(Optional.of(categoria2));

        Assertions.assertThrows( NoAutorizadoException.class ,
                ()-> postService.actualizarPost(postRequestDto,1L,"ajeno@mail.com"));

        verify(postRepositoryPort,never()).actualizarPost(post);
    }

    @Test
    void usuarioAdminPuedeActualizarPostAjeno(){
        PostRepositoryPort postRepositoryPort = Mockito.mock(PostRepositoryPort.class);
        UsuarioRepositoryPort usuarioRepositoryPort = Mockito.mock(UsuarioRepositoryPort.class);
        CategoriaRepositoryPort categoriaRepositoryPort = Mockito.mock(CategoriaRepositoryPort.class);
        ActualizarPostService postService = new ActualizarPostService(postRepositoryPort,usuarioRepositoryPort,
                categoriaRepositoryPort);

        Usuario usuario = new Usuario(10L,"Usuario","mail@mail.com",1,"prueba");
        Usuario usuarioAjeno = new Usuario(20L,"UsuarioAjeno","ajeno@mail.com",1,"ajeno");
        usuarioAjeno.setRol(Rol.ADMIN);

        Categoria categoria = new Categoria("java");
        Categoria categoria2 = new Categoria("python");

        Set<Categoria> categorias = new HashSet<>();
        categorias.add(categoria);
        categorias.add(categoria2);

        Post post = new Post("titulo","descripción",usuario,categorias);
        categorias.remove(categoria2);
        Post postActualizado = new Post("titulo Actualizado","descripción Actualizada",usuario,categorias);

        PostRequestDto postRequestDto = new PostRequestDto();
        postRequestDto.setTitulo("titulo Actualizado");
        postRequestDto.setDescripcion("descripción Actualizada");
        Set<Long> categoriasActualizada = new HashSet<>();
        categoriasActualizada.add(1L);
        postRequestDto.setCategoriaIds(categoriasActualizada);

        when(postRepositoryPort.findPostById(1L)).thenReturn(post);
        when(postRepositoryPort.actualizarPost(post)).thenReturn(postActualizado);
        when(usuarioRepositoryPort.obtenerUsuarioPorMail("mail@mail.com")).thenReturn(Optional.of(usuario));
        when(usuarioRepositoryPort.obtenerUsuarioPorMail("ajeno@mail.com")).thenReturn(Optional.of(usuarioAjeno));
        when(categoriaRepositoryPort.buscarPorId(1L)).thenReturn(Optional.of(categoria));
        when(categoriaRepositoryPort.buscarPorId(2L)).thenReturn(Optional.of(categoria2));

        Post postResponse = postService.actualizarPost(postRequestDto,1L,"ajeno@mail.com");

        Assertions.assertEquals("titulo Actualizado", postResponse.getTitulo());
        Assertions.assertEquals("descripción Actualizada", postResponse.getDescripcion());
        Assertions.assertTrue(postResponse.getCategorias().contains(categoria));
        Assertions.assertEquals(1, postResponse.getCategorias().size());
    }

    @Test
    public void crearComentarioValido() {
        ComentarioRepositoryPort comentarioRepositoryPort = Mockito.mock(ComentarioRepositoryPort.class);
        PostRepositoryPort postRepositoryPort = Mockito.mock(PostRepositoryPort.class);
        UsuarioRepositoryPort usuarioRepositoryPort = Mockito.mock(UsuarioRepositoryPort.class);

        CrearComentarioService crearComentarioService = new CrearComentarioService(comentarioRepositoryPort, usuarioRepositoryPort,postRepositoryPort);

        Usuario usuario = new Usuario(10L,"Usuario","mail@mail.com",1,"prueba");
        Categoria categoria = new Categoria("java");
        Set<Categoria> categorias = new HashSet<>();
        categorias.add(categoria);

        Post post = new Post("titulo","descripción",usuario,categorias);
        post.setId(1L);

        ComentarioRequestDto comentarioRequestDto = new ComentarioRequestDto();
        comentarioRequestDto.setComentario("Muy bueno!!!");

        Comentario comentario = new Comentario(10L,"Muy bueno!!!",usuario,post);

        when(postRepositoryPort.findPostById(1L)).thenReturn(post);
        when(usuarioRepositoryPort.obtenerUsuarioPorMail("mail@mail.com")).thenReturn(Optional.of(usuario));
        when(postRepositoryPort.crearComentario(1L,comentarioRequestDto,usuario)).thenReturn(comentario);

        Comentario comentarioResponse = crearComentarioService.crearComentario(1L,comentarioRequestDto,"mail@mail.com");

        Assertions.assertEquals("Muy bueno!!!",comentarioResponse.getComentario());

    }

    @Test
    public void obtenerComentarios() {
        ComentarioRepositoryPort comentarioRepositoryPort = Mockito.mock(ComentarioRepositoryPort.class);
        PostRepositoryPort postRepositoryPort = Mockito.mock(PostRepositoryPort.class);

        ObtenerComentariosService obtenerComentariosService = new ObtenerComentariosService(postRepositoryPort);

        Usuario usuario = new Usuario(10L,"Usuario","mail@mail.com",1,"prueba");
        Categoria categoria = new Categoria("java");
        Set<Categoria> categorias = new HashSet<>();
        categorias.add(categoria);

        Post post = new Post("titulo","descripción",usuario,categorias);
        post.setId(1L);

        Comentario comentario1 = new Comentario(10L,"Muy bueno!!!",usuario,post);

        Comentario comentario2 = new Comentario(10L,"Excelente",usuario,post);

        List<Comentario> comentarioResponseList = new ArrayList<>();
        comentarioResponseList.add(comentario1);
        comentarioResponseList.add(comentario2);

        when(postRepositoryPort.findPostById(1L)).thenReturn(post);
        when(postRepositoryPort.obtenerComentarios(1L)).thenReturn(comentarioResponseList);

        List<Comentario> comentarioResponseListActual = obtenerComentariosService.obtenerComentarios(1L);

        Assertions.assertFalse(comentarioResponseListActual.isEmpty());
        Assertions.assertEquals("Muy bueno!!!",comentarioResponseListActual.get(0).getComentario());
        Assertions.assertEquals("Excelente",comentarioResponseListActual.get(1).getComentario());

    }
}
