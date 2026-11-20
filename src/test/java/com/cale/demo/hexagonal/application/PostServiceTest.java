package com.cale.demo.hexagonal.application;

import com.cale.demo.application.pagination.PageQuery;
import com.cale.demo.application.pagination.PageResult;
import com.cale.demo.application.port.in.post.ActualizarPostCommand;
import com.cale.demo.application.port.in.post.CrearPostCommand;
import com.cale.demo.application.port.out.categoria.CategoriaRepositoryPort;
import com.cale.demo.application.port.out.comentario.ComentarioRepositoryPort;
import com.cale.demo.application.port.out.post.PostRepositoryPort;
import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.application.service.comentario.CrearComentarioService;
import com.cale.demo.application.service.post.*;
import com.cale.demo.domain.*;
import com.cale.demo.excepciones.NoAutorizadoException;
import com.cale.demo.excepciones.OperacionInvalidaException;
import com.cale.demo.excepciones.RecursoNoEncontradoException;
import com.cale.demo.infrastructure.adapter.out.PostRepositoryAdapter;
import com.cale.demo.infrastructure.persistence.entity.categoria.SpringDataCategoriaRepository;
import com.cale.demo.infrastructure.persistence.entity.post.SpringDataPostRepository;
import com.cale.demo.infrastructure.persistence.entity.usuario.SpringDataUsuarioRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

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
    public void crearPostDebeLanzarExcepcionSiCategoriasSonNull(){
        PostRepositoryPort postRepositoryPort = Mockito.mock(PostRepositoryPort.class);
        CategoriaRepositoryPort categoriaRepositoryPort = Mockito.mock(CategoriaRepositoryPort.class);
        UsuarioRepositoryPort usuarioRepositoryPort = Mockito.mock(UsuarioRepositoryPort.class);
        CrearPostService postService = new CrearPostService(postRepositoryPort,
                usuarioRepositoryPort, categoriaRepositoryPort);

        Set<Long> categoriasId =null;
        CrearPostCommand crearPostCommand = new CrearPostCommand("test","Test Test",categoriasId);

        Usuario usuario = new Usuario(10L,"Gas","mail@mail.com",1,"prueba");

        when(usuarioRepositoryPort.obtenerUsuarioPorMail("mail@mail.com")).thenReturn(Optional.of(usuario));

        Assertions.assertThrows( OperacionInvalidaException.class, ()->
                postService.createPost(crearPostCommand,"mail@mail.com"));

        verify(postRepositoryPort, never()).createPost(any(Post.class));

    }

    @Test
    public void crearPostDebeLanzarExcepcionSiCategoriasEstanVacias(){
        PostRepositoryPort postRepositoryPort = Mockito.mock(PostRepositoryPort.class);
        CategoriaRepositoryPort categoriaRepositoryPort = Mockito.mock(CategoriaRepositoryPort.class);
        UsuarioRepositoryPort usuarioRepositoryPort = Mockito.mock(UsuarioRepositoryPort.class);
        CrearPostService postService = new CrearPostService(postRepositoryPort,
                usuarioRepositoryPort, categoriaRepositoryPort);

        Set<Long> categoriasId =new HashSet<>();
        CrearPostCommand crearPostCommand = new CrearPostCommand("test","Test Test",categoriasId);

        Usuario usuario = new Usuario(10L,"Gas","mail@mail.com",1,"prueba");

        when(usuarioRepositoryPort.obtenerUsuarioPorMail("mail@mail.com")).thenReturn(Optional.of(usuario));

        Assertions.assertThrows( OperacionInvalidaException.class, ()->
                postService.createPost(crearPostCommand,"mail@mail.com"));

        verify(postRepositoryPort, never()).createPost(any(Post.class));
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

        PageQuery pageQuery = new PageQuery(0, 10);

        PageResult<Post> pageResult = new PageResult<>(
                List.of(post),
                0,
                10,
                1L,
                1
        );

        when(postRepositoryPort.findAll(pageQuery)).thenReturn(pageResult);
        PageResult<Post> resultado =
                postService.obtenerPosts(pageQuery, null, null);

        Assertions.assertEquals(1, resultado.getTotalElements());
        Assertions.assertEquals(1, resultado.getTotalPages());

        Assertions.assertEquals(1L, resultado.getContent().get(0).getId());
        Assertions.assertEquals("titulo", resultado.getContent().get(0).getTitulo());
        Assertions.assertEquals("descripción", resultado.getContent().get(0).getDescripcion());

        verify(postRepositoryPort).findAll(pageQuery);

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
                () -> postService.obtenerPosts(pageQuery, null, 10L)
        );

        verify(postRepositoryPort).findByUsuarioId(pageQuery, 10L);
        verify(postRepositoryPort, never()).findByTituloContainingIgnoreCase(any(), anyString());
    }

    @Test
    void obtenerPostsDebeDarPrioridadAlFiltroPorTitulo() {
        PostRepositoryPort postRepositoryPort = Mockito.mock(PostRepositoryPort.class);
        ObtenerPostsService postService = new ObtenerPostsService(postRepositoryPort);

        Usuario usuario = new Usuario(10L,"Usuario","mail@mail.com",1,"prueba");
        Categoria categoria = new Categoria("java");
        Set<Categoria> categorias = new HashSet<>();
        categorias.add(categoria);

        Post post = new Post("titulo","descripción",usuario,categorias);
        post.setId(1L);

        PageQuery pageQuery = new PageQuery(0, 10);

        PageResult<Post> pageResult = new PageResult<>(
                List.of(post),
                0,
                10,
                1L,
                1
        );

        when(postRepositoryPort.findByTituloContainingIgnoreCase(pageQuery, "titulo"))
                .thenReturn(pageResult);

        PageResult<Post> resultado =
                postService.obtenerPosts(pageQuery, "titulo", 10L);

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

        PostRepositoryAdapter adapter =
                new PostRepositoryAdapter(repository, usuarioRepository, categoriaRepository);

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

        Set<Categoria> categoriasOriginales = new HashSet<>();
        categoriasOriginales.add(categoria);

        Post post = new Post(
                "titulo",
                "descripción",
                usuario,
                categoriasOriginales
        );
        post.setId(1L);

        Set<Categoria> categoriasEsperadas = new HashSet<>();
        categoriasEsperadas.add(categoria);
        categoriasEsperadas.add(categoria2);

        Post postActualizado = new Post(
                "titulo Actualizado",
                "descripción Actualizada",
                usuario,
                categoriasEsperadas
        );

        Set<Long> categoriasActualizada = new HashSet<>();
        categoriasActualizada.add(1L);
        categoriasActualizada.add(2L);

        ActualizarPostCommand actualizarPostCommand = new ActualizarPostCommand("titulo Actualizado","descripción Actualizada",
                categoriasActualizada);

        when(postRepositoryPort.findPostById(1L)).thenReturn(post);
        when(postRepositoryPort.actualizarPost(post)).thenReturn(postActualizado);
        when(usuarioRepositoryPort.obtenerUsuarioPorMail("mail@mail.com")).thenReturn(Optional.of(usuario));
        when(categoriaRepositoryPort.buscarPorId(1L)).thenReturn(Optional.of(categoria));
        when(categoriaRepositoryPort.buscarPorId(2L)).thenReturn(Optional.of(categoria2));

        Post postResponse = postService.actualizarPost(actualizarPostCommand,1L,"mail@mail.com");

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

        Set<Long> categoriasActualizada = new HashSet<>();
        categoriasActualizada.add(1L);
        ActualizarPostCommand actualizarPostCommand = new ActualizarPostCommand("titulo Actualizado","descripción Actualizada",
                categoriasActualizada);

        when(postRepositoryPort.findPostById(1L)).thenReturn(post);
        when(usuarioRepositoryPort.obtenerUsuarioPorMail("mail@mail.com")).thenReturn(Optional.of(usuario));
        when(usuarioRepositoryPort.obtenerUsuarioPorMail("ajeno@mail.com")).thenReturn(Optional.of(usuarioAjeno));
        when(categoriaRepositoryPort.buscarPorId(1L)).thenReturn(Optional.of(categoria));
        when(categoriaRepositoryPort.buscarPorId(2L)).thenReturn(Optional.of(categoria2));

        Assertions.assertThrows( NoAutorizadoException.class ,
                ()-> postService.actualizarPost(actualizarPostCommand,1L,"ajeno@mail.com"));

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

        Post post = new Post("titulo", "descripción", usuario, categorias);
        post.setId(1L);

        Set<Categoria> categoriasEsperadas = new HashSet<>();
        categoriasEsperadas.add(categoria);

        Post postActualizado = new Post(
                "titulo Actualizado",
                "descripción Actualizada",
                usuario,
                categoriasEsperadas
        );

        Set<Long> categoriasActualizada = new HashSet<>();
        categoriasActualizada.add(1L);
        ActualizarPostCommand actualizarPostCommand = new ActualizarPostCommand("titulo Actualizado","descripción Actualizada",
                categoriasActualizada);

        when(postRepositoryPort.findPostById(1L)).thenReturn(post);
        when(postRepositoryPort.actualizarPost(post)).thenReturn(postActualizado);
        when(usuarioRepositoryPort.obtenerUsuarioPorMail("mail@mail.com")).thenReturn(Optional.of(usuario));
        when(usuarioRepositoryPort.obtenerUsuarioPorMail("ajeno@mail.com")).thenReturn(Optional.of(usuarioAjeno));
        when(categoriaRepositoryPort.buscarPorId(1L)).thenReturn(Optional.of(categoria));
        when(categoriaRepositoryPort.buscarPorId(2L)).thenReturn(Optional.of(categoria2));

        Post postResponse = postService.actualizarPost(actualizarPostCommand,1L,"ajeno@mail.com");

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

        CrearComentarioService crearComentarioService = new CrearComentarioService(comentarioRepositoryPort, usuarioRepositoryPort);

        Usuario usuario = new Usuario(10L,"Usuario","mail@mail.com",1,"prueba");
        Categoria categoria = new Categoria("java");
        Set<Categoria> categorias = new HashSet<>();
        categorias.add(categoria);

        Post post = new Post("titulo","descripción",usuario,categorias);
        post.setId(1L);

        Comentario comentario = new Comentario(10L,"Muy bueno!!!",usuario,post);

        when(postRepositoryPort.findPostById(1L)).thenReturn(post);
        when(usuarioRepositoryPort.obtenerUsuarioPorMail("mail@mail.com")).thenReturn(Optional.of(usuario));
        when(comentarioRepositoryPort.crearComentario(1L,"Muy bueno!!!",usuario)).thenReturn(comentario);

        Comentario comentarioResponse = crearComentarioService.crearComentario(1L,"Muy bueno!!!","mail@mail.com");

        Assertions.assertEquals("Muy bueno!!!",comentarioResponse.getComentario());

    }

    @Test
    void usuarioPuedeReemplazarLasCategoriasDeSuPost() {

        PostRepositoryPort postRepositoryPort =
                Mockito.mock(PostRepositoryPort.class);
        UsuarioRepositoryPort usuarioRepositoryPort =
                Mockito.mock(UsuarioRepositoryPort.class);
        CategoriaRepositoryPort categoriaRepositoryPort =
                Mockito.mock(CategoriaRepositoryPort.class);

        ActualizarPostService postService = new ActualizarPostService(
                postRepositoryPort,
                usuarioRepositoryPort,
                categoriaRepositoryPort
        );

        Usuario usuario = new Usuario(
                10L, "Usuario", "mail@mail.com", 1, "prueba"
        );

        Categoria java = new Categoria("java");
        Categoria python = new Categoria("python");

        Set<Categoria> categoriasOriginales = new HashSet<>();
        categoriasOriginales.add(java);
        categoriasOriginales.add(python);

        Post post = new Post(
                "titulo",
                "descripción",
                usuario,
                categoriasOriginales
        );
        post.setId(1L);

        Set<Long> categoriasActualizadas = new HashSet<>();
        categoriasActualizadas.add(1L);

        ActualizarPostCommand command = new ActualizarPostCommand(
                "titulo actualizado",
                "descripción actualizada",
                categoriasActualizadas
        );

        when(postRepositoryPort.findPostById(1L))
                .thenReturn(post);

        when(usuarioRepositoryPort.obtenerUsuarioPorMail("mail@mail.com"))
                .thenReturn(Optional.of(usuario));

        when(categoriaRepositoryPort.buscarPorId(1L))
                .thenReturn(Optional.of(java));

        when(postRepositoryPort.actualizarPost(any(Post.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Post resultado = postService.actualizarPost(
                command,
                1L,
                "mail@mail.com"
        );

        Assertions.assertEquals(1, resultado.getCategorias().size());
        Assertions.assertTrue(resultado.getCategorias().contains(java));
        Assertions.assertFalse(resultado.getCategorias().contains(python));

        verify(postRepositoryPort).actualizarPost(post);
    }

    @Test
    void lanzaExcepcionSiUsuarioReemplazaLasCategoriasDeSuPostConCategoriasNulas() {

        PostRepositoryPort postRepositoryPort =
                Mockito.mock(PostRepositoryPort.class);
        UsuarioRepositoryPort usuarioRepositoryPort =
                Mockito.mock(UsuarioRepositoryPort.class);
        CategoriaRepositoryPort categoriaRepositoryPort =
                Mockito.mock(CategoriaRepositoryPort.class);

        ActualizarPostService postService = new ActualizarPostService(
                postRepositoryPort,
                usuarioRepositoryPort,
                categoriaRepositoryPort
        );

        Usuario usuario = new Usuario(
                10L, "Usuario", "mail@mail.com", 1, "prueba"
        );

        Categoria java = new Categoria("java");
        Categoria python = new Categoria("python");

        Set<Categoria> categoriasOriginales = new HashSet<>();
        categoriasOriginales.add(java);
        categoriasOriginales.add(python);

        Post post = new Post(
                "titulo",
                "descripción",
                usuario,
                categoriasOriginales
        );
        post.setId(1L);

        Set<Long> categoriasActualizadas = null;


        ActualizarPostCommand command = new ActualizarPostCommand(
                "titulo actualizado",
                "descripción actualizada",
                categoriasActualizadas
        );

        when(postRepositoryPort.findPostById(1L))
                .thenReturn(post);

        when(usuarioRepositoryPort.obtenerUsuarioPorMail("mail@mail.com"))
                .thenReturn(Optional.of(usuario));

        Assertions.assertThrows(OperacionInvalidaException.class,
                ()-> postService.actualizarPost(command,1L,"mail@mail.com"));

        verify(postRepositoryPort, never()).actualizarPost(any(Post.class));
    }

    @Test
    void lanzaExcepcionSiUsuarioReemplazaLasCategoriasDeSuPostConCategoriasVacias() {

        PostRepositoryPort postRepositoryPort =
                Mockito.mock(PostRepositoryPort.class);
        UsuarioRepositoryPort usuarioRepositoryPort =
                Mockito.mock(UsuarioRepositoryPort.class);
        CategoriaRepositoryPort categoriaRepositoryPort =
                Mockito.mock(CategoriaRepositoryPort.class);

        ActualizarPostService postService = new ActualizarPostService(
                postRepositoryPort,
                usuarioRepositoryPort,
                categoriaRepositoryPort
        );

        Usuario usuario = new Usuario(
                10L, "Usuario", "mail@mail.com", 1, "prueba"
        );

        Categoria java = new Categoria("java");
        Categoria python = new Categoria("python");

        Set<Categoria> categoriasOriginales = new HashSet<>();
        categoriasOriginales.add(java);
        categoriasOriginales.add(python);

        Post post = new Post(
                "titulo",
                "descripción",
                usuario,
                categoriasOriginales
        );
        post.setId(1L);

        Set<Long> categoriasActualizadas = new HashSet<>();


        ActualizarPostCommand command = new ActualizarPostCommand(
                "titulo actualizado",
                "descripción actualizada",
                categoriasActualizadas
        );

        when(postRepositoryPort.findPostById(1L))
                .thenReturn(post);

        when(usuarioRepositoryPort.obtenerUsuarioPorMail("mail@mail.com"))
                .thenReturn(Optional.of(usuario));

        Assertions.assertThrows(OperacionInvalidaException.class,
                ()-> postService.actualizarPost(command,1L,"mail@mail.com"));

        verify(postRepositoryPort, never()).actualizarPost(any(Post.class));
    }

}
