package com.cale.demo.hexagonal.application;

import com.cale.demo.application.port.out.comentario.ComentarioRepositoryPort;
import com.cale.demo.application.port.out.post.PostRepositoryPort;
import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.application.service.comentario.CrearComentarioService;
import com.cale.demo.application.service.comentario.ObtenerComentariosService;
import com.cale.demo.domain.Categoria;
import com.cale.demo.domain.Post;
import com.cale.demo.domain.Usuario;
import com.cale.demo.infrastructure.adapter.in.web.dto.request.ComentarioRequestDto;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.ComentarioResponseDto;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.mockito.Mockito.when;

public class ComentarioServiceTest {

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

        ComentarioRequestDto comentarioRequestDto = new ComentarioRequestDto();
        comentarioRequestDto.setComentario("Muy bueno!!!");

        ComentarioResponseDto comentarioResponseDto = new ComentarioResponseDto();
        comentarioResponseDto.setComentario("Muy bueno!!!");

        when(postRepositoryPort.findPostById(1L)).thenReturn(post);
        when(usuarioRepositoryPort.obtenerUsuario("mail@mail.com")).thenReturn(usuario);
        when(comentarioRepositoryPort.guardarComentario(1L,comentarioRequestDto,usuario)).thenReturn(comentarioResponseDto);

        ComentarioResponseDto comentarioResponseDtoActual = crearComentarioService.crearComentario(1L,comentarioRequestDto,"mail@mail.com");

        Assertions.assertEquals("Muy bueno!!!",comentarioResponseDtoActual.getComentario());

    }

    @Test
    public void obtenerComentarios() {
        ComentarioRepositoryPort comentarioRepositoryPort = Mockito.mock(ComentarioRepositoryPort.class);
        PostRepositoryPort postRepositoryPort = Mockito.mock(PostRepositoryPort.class);

        ObtenerComentariosService obtenerComentariosService = new ObtenerComentariosService(comentarioRepositoryPort);

        Usuario usuario = new Usuario(10L,"Usuario","mail@mail.com",1,"prueba");
        Categoria categoria = new Categoria("java");
        Set<Categoria> categorias = new HashSet<>();
        categorias.add(categoria);

        Post post = new Post("titulo","descripción",usuario,categorias);
        post.setId(1L);

        ComentarioResponseDto comentarioResponseDto1 = new ComentarioResponseDto();
        comentarioResponseDto1.setComentario("Muy bueno!!!");

        ComentarioResponseDto comentarioResponseDto2 = new ComentarioResponseDto();
        comentarioResponseDto2.setComentario("Excelente");

        List<ComentarioResponseDto> comentarioResponseDtoList = new ArrayList<>();
        comentarioResponseDtoList.add(comentarioResponseDto1);
        comentarioResponseDtoList.add(comentarioResponseDto2);

        when(postRepositoryPort.findPostById(1L)).thenReturn(post);
        when(comentarioRepositoryPort.obtenerComentarios(1L)).thenReturn(comentarioResponseDtoList);

        List<ComentarioResponseDto> comentarioResponseDtoListActual = obtenerComentariosService.obtenerComentarios(1L);

        Assertions.assertFalse(comentarioResponseDtoList.isEmpty());
        Assertions.assertEquals("Muy bueno!!!",comentarioResponseDtoListActual.get(0).getComentario());
        Assertions.assertEquals("Excelente",comentarioResponseDtoListActual.get(1).getComentario());

    }

}
