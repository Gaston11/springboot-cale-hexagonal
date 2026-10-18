package com.cale.demo.hexagonal.application;

import com.cale.demo.application.port.out.categoria.CategoriaRepositoryPort;
import com.cale.demo.application.port.out.post.PostRepositoryPort;
import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.application.service.post.CrearPostService;
import com.cale.demo.application.service.post.ObtenerPostsService;
import com.cale.demo.domain.Categoria;
import com.cale.demo.domain.Post;
import com.cale.demo.domain.Usuario;
import com.cale.demo.infrastructure.adapter.in.web.dto.request.PostRequestDto;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.PageResponse;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.PostResponseDto;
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

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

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
    public void obtenerPosts() {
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
}
