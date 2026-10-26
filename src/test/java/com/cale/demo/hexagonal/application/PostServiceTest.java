package com.cale.demo.hexagonal.application;

import com.cale.demo.application.port.out.categoria.CategoriaRepositoryPort;
import com.cale.demo.application.port.out.post.PostRepositoryPort;
import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.application.service.post.ActualizarPostService;
import com.cale.demo.application.service.post.CrearPostService;
import com.cale.demo.application.service.post.EliminarPostService;
import com.cale.demo.application.service.post.ObtenerPostsService;
import com.cale.demo.domain.Categoria;
import com.cale.demo.domain.Post;
import com.cale.demo.domain.Rol;
import com.cale.demo.domain.Usuario;
import com.cale.demo.exepciones.NoAutorizadoException;
import com.cale.demo.exepciones.RecursoNoEncontradoException;
import com.cale.demo.infrastructure.adapter.in.web.dto.request.PostRequestDto;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.PageResponse;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.PostResponseDto;
import com.cale.demo.infrastructure.adapter.out.PostRepositoryAdapter;
import com.cale.demo.infrastructure.persistence.entity.categoria.SpringDataCategoriaRepository;
import com.cale.demo.infrastructure.persistence.entity.post.SpringDataPostRepository;
import com.cale.demo.infrastructure.persistence.entity.usuario.SpringDataUsuarioRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.mockito.Mockito.*;

public class PostServiceTest {

    @Test
    public void crearPost() {

        PostRepositoryPort postRepositoryPort = Mockito.mock(PostRepositoryPort.class);
        CategoriaRepositoryPort categoriaRepositoryPort = Mockito.mock(CategoriaRepositoryPort.class);
        UsuarioRepositoryPort usuarioRepositoryPort = Mockito.mock(UsuarioRepositoryPort.class);
        CrearPostService postService = new CrearPostService(postRepositoryPort,
                usuarioRepositoryPort, categoriaRepositoryPort);

        PostRequestDto  postRequestDto = new PostRequestDto();
        postRequestDto.setTitulo("Test");
        postRequestDto.setDescripcion("Test Test");
        Set<Long> categoriasId = new HashSet<>();
        categoriasId.add(1L);
        postRequestDto.setCategoriaIds(categoriasId);
        Categoria categoria = new Categoria("java");
        Set<Categoria> categorias = new HashSet<>();
        categorias.add(categoria);

        Usuario usuario = new Usuario(10L,"Gas","mail@mail.com",1,"prueba");
        Post post = new Post(postRequestDto.getTitulo(),postRequestDto.getDescripcion(),
                usuario,categorias);
        post.setId(9L);

        when(categoriaRepositoryPort.buscarPorId(1L)).thenReturn(Optional.of(categoria));
        when(usuarioRepositoryPort.obtenerUsuario("mail@mail.com")).thenReturn(usuario);
        when(postRepositoryPort.createPost(Mockito.any(Post.class))).thenReturn(post);

        PostResponseDto postResponseDto = postService.createPost(postRequestDto,"mail@mail.com");

        Assertions.assertEquals(postResponseDto.getTitulo(),postRequestDto.getTitulo());
        Assertions.assertEquals(postResponseDto.getDescripcion(),postRequestDto.getDescripcion());
        Assertions.assertEquals(postResponseDto.getUsuario().getNombre(),usuario.getNombre());
        Assertions.assertEquals("mail@mail.com",usuario.getEmail());
        Assertions.assertEquals(9L, postResponseDto.getId());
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
        post.setTitulo("titulo");
        post.setDescripcion("descripcion");

        Pageable pageable = PageRequest.of(0, 1);

        Page<Post> pagina =
                new PageImpl<>(List.of(post), pageable, 1);

        when(postRepositoryPort.findAll(pageable)).thenReturn(pagina);
        PageResponse<PostResponseDto> resultado =
                postService.obtenerPosts(pageable, null, null);

        Assertions.assertEquals(0, resultado.getPaginaActual());
        Assertions.assertEquals(1, resultado.getTamanioPagina());
        Assertions.assertEquals(1L, resultado.getTotalElementos());
        Assertions.assertEquals(1, resultado.getTotalPaginas());

        Assertions.assertEquals(1, resultado.getContenido().size());
        Assertions.assertEquals(1L, resultado.getContenido().get(0).getId());
        Assertions.assertEquals("titulo", resultado.getContenido().get(0).getTitulo());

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
        post.setTitulo("titulo");
        post.setDescripcion("descripcion");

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
        post.setTitulo("titulo");
        post.setDescripcion("descripcion");

        Page<Post> pagina =
                new PageImpl<>(List.of(post), pageable, 1);

        when(postRepositoryPort.findByTituloContainingIgnoreCase(pageable, "titulo"))
                .thenReturn(pagina);

        PageResponse<PostResponseDto> resultado =
                postService.obtenerPosts(pageable, "titulo", 10L);

        Assertions.assertEquals(1, resultado.getContenido().size());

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
        post.setTitulo("titulo");
        post.setDescripcion("descripcion");

        when(postRepositoryPort.findPostById(1L))
                .thenReturn(post);

        Assertions.assertDoesNotThrow(
                () -> postService.obtenerPostPorID(1L)
        );

        verify(postRepositoryPort).findPostById(1L);
        PostResponseDto resultado = postService.obtenerPostPorID(1L);
        Assertions.assertEquals("titulo",resultado.getTitulo());
        Assertions.assertEquals("descripcion",resultado.getDescripcion());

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
        post.setTitulo("titulo");
        post.setDescripcion("descripcion");

        when(usuarioRepositoryPort.obtenerUsuario("mail@mail.com")).thenReturn(usuario);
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
        post.setTitulo("titulo");
        post.setDescripcion("descripcion");

        Usuario usuarioOtro = new Usuario(20L,"UsuarioOtro","otro@mail.com",1,"otro");

        when(usuarioRepositoryPort.obtenerUsuario("mail@mail.com")).thenReturn(usuario);
        when(usuarioRepositoryPort.obtenerUsuario("OTRO@mail.com")).thenReturn(usuarioOtro);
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
        post.setTitulo("titulo");
        post.setDescripcion("descripcion");

        Usuario usuarioAdmin = new Usuario(20L,"admin","admin@mail.com",1,"admin");
        usuarioAdmin.setRol(Rol.ADMIN);

        when(usuarioRepositoryPort.obtenerUsuario("mail@mail.com")).thenReturn(usuario);
        when(usuarioRepositoryPort.obtenerUsuario("admin@mail.com")).thenReturn(usuarioAdmin);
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
        when(usuarioRepositoryPort.obtenerUsuario("mail@mail.com")).thenReturn(usuario);
        when(categoriaRepositoryPort.buscarPorId(1L)).thenReturn(Optional.of(categoria));
        when(categoriaRepositoryPort.buscarPorId(2L)).thenReturn(Optional.of(categoria2));

        PostResponseDto postResponseDto = postService.actualizarPost(postRequestDto,1L,"mail@mail.com");

        verify(postRepositoryPort).actualizarPost(post);
        Assertions.assertEquals("titulo Actualizado", postResponseDto.getTitulo());
        Assertions.assertEquals("descripción Actualizada", postResponseDto.getDescripcion());
        Assertions.assertTrue(postResponseDto.getNombreCategorias().contains("java"));
        Assertions.assertTrue(postResponseDto.getNombreCategorias().contains("python"));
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

        PostRequestDto postRequestDto = new PostRequestDto();
        postRequestDto.setTitulo("titulo Actualizado");
        postRequestDto.setDescripcion("descripción Actualizada");
        Set<Long> categoriasActualizada = new HashSet<>();
        categoriasActualizada.add(1L);
        postRequestDto.setCategoriaIds(categoriasActualizada);

        when(postRepositoryPort.findPostById(1L)).thenReturn(post);
        when(usuarioRepositoryPort.obtenerUsuario("mail@mail.com")).thenReturn(usuario);
        when(usuarioRepositoryPort.obtenerUsuario("ajeno@mail.com")).thenReturn(usuarioAjeno);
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
        when(usuarioRepositoryPort.obtenerUsuario("mail@mail.com")).thenReturn(usuario);
        when(usuarioRepositoryPort.obtenerUsuario("ajeno@mail.com")).thenReturn(usuarioAjeno);
        when(categoriaRepositoryPort.buscarPorId(1L)).thenReturn(Optional.of(categoria));
        when(categoriaRepositoryPort.buscarPorId(2L)).thenReturn(Optional.of(categoria2));

        PostResponseDto postResponseDto = postService.actualizarPost(postRequestDto,1L,"ajeno@mail.com");

        verify(postRepositoryPort).actualizarPost(post);
        Assertions.assertEquals("titulo Actualizado", postResponseDto.getTitulo());
        Assertions.assertEquals("descripción Actualizada", postResponseDto.getDescripcion());
        Assertions.assertTrue(postResponseDto.getNombreCategorias().contains("java"));
        Assertions.assertEquals(1, postResponseDto.getNombreCategorias().size());
    }
}
