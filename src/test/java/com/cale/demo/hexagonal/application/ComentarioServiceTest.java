package com.cale.demo.hexagonal.application;

import com.cale.demo.application.port.out.comentario.ComentarioRepositoryPort;
import com.cale.demo.application.port.out.post.PostRepositoryPort;
import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.application.service.comentario.EliminarComentarioService;
import com.cale.demo.domain.Post;
import com.cale.demo.domain.Usuario;
import com.cale.demo.infrastructure.persistence.entity.comentario.SpringDataComentarioRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class ComentarioServiceTest {

    @Test
    public void eliminarComentarioValido() {
        ComentarioRepositoryPort comentarioRepositoryPort = Mockito.mock(ComentarioRepositoryPort.class);
        UsuarioRepositoryPort usuarioRepositoryPort = Mockito.mock(UsuarioRepositoryPort.class);
        PostRepositoryPort postRepositoryPort = Mockito.mock(PostRepositoryPort.class);
        SpringDataComentarioRepository springDataComentarioRepositoryPort = Mockito.mock(SpringDataComentarioRepository.class);

        EliminarComentarioService eliminarComentarioService = new EliminarComentarioService(comentarioRepositoryPort,usuarioRepositoryPort);

        Usuario usuario = new Usuario(10L,"Usuario","mail@mail.com",1,"prueba");
        Post post = new Post("titulo","descripción",usuario,null);
        //Comentario comentario = new Comentario(1L,"Hola",usuario,post);

        when(springDataComentarioRepositoryPort.existsById(Mockito.anyLong()) ).thenReturn(true);
        when(usuarioRepositoryPort.obtenerUsuario("mail@mail.com")).thenReturn(usuario);
        when(comentarioRepositoryPort.obtenerUsuario(1L)).thenReturn(usuario);

        Assertions.assertDoesNotThrow( ()-> eliminarComentarioService.eliminarComentario(1L,"mail@mail.com"));
        verify(comentarioRepositoryPort).eliminarComentario(1L);

    }

}
