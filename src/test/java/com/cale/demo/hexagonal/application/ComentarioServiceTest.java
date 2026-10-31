package com.cale.demo.hexagonal.application;

import com.cale.demo.application.port.out.comentario.ComentarioRepositoryPort;
import com.cale.demo.application.port.out.post.PostRepositoryPort;
import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.application.service.comentario.EliminarComentarioService;
import com.cale.demo.domain.Post;
import com.cale.demo.domain.Rol;
import com.cale.demo.domain.Usuario;
import com.cale.demo.exepciones.NoAutorizadoException;
import com.cale.demo.infrastructure.persistence.entity.comentario.SpringDataComentarioRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.mockito.Mockito.*;

public class ComentarioServiceTest {

    @Test
    public void usuarioPuedeEliminarComentarioPropio() {
        ComentarioRepositoryPort comentarioRepositoryPort = Mockito.mock(ComentarioRepositoryPort.class);
        UsuarioRepositoryPort usuarioRepositoryPort = Mockito.mock(UsuarioRepositoryPort.class);
        SpringDataComentarioRepository springDataComentarioRepositoryPort = Mockito.mock(SpringDataComentarioRepository.class);

        EliminarComentarioService eliminarComentarioService = new EliminarComentarioService(comentarioRepositoryPort,usuarioRepositoryPort);

        Usuario usuario = new Usuario(10L,"Usuario","mail@mail.com",1,"prueba");

        when(springDataComentarioRepositoryPort.existsById(Mockito.anyLong()) ).thenReturn(true);
        when(usuarioRepositoryPort.obtenerUsuario("mail@mail.com")).thenReturn(usuario);
        when(comentarioRepositoryPort.obtenerUsuario(1L)).thenReturn(usuario);

        Assertions.assertDoesNotThrow( ()-> eliminarComentarioService.eliminarComentario(1L,"mail@mail.com"));
        verify(comentarioRepositoryPort).eliminarComentario(1L);

    }

    @Test
    public void usuarioNoPuedeEliminarComentarioAjeno() {
        ComentarioRepositoryPort comentarioRepositoryPort = Mockito.mock(ComentarioRepositoryPort.class);
        UsuarioRepositoryPort usuarioRepositoryPort = Mockito.mock(UsuarioRepositoryPort.class);
        SpringDataComentarioRepository springDataComentarioRepositoryPort = Mockito.mock(SpringDataComentarioRepository.class);

        EliminarComentarioService eliminarComentarioService = new EliminarComentarioService(comentarioRepositoryPort,usuarioRepositoryPort);

        Usuario usuario = new Usuario(10L,"Usuario","mail@mail.com",1,"prueba");
        Usuario usuarioAjeno = new Usuario(11L,"Otro","NUEVO@mail.com",1,"nuevo");

        when(springDataComentarioRepositoryPort.existsById(Mockito.anyLong()) ).thenReturn(true);
        when(usuarioRepositoryPort.obtenerUsuario("mail@mail.com")).thenReturn(usuario);
        when(comentarioRepositoryPort.obtenerUsuario(1L)).thenReturn(usuario);
        when(usuarioRepositoryPort.obtenerUsuario("NUEVO@mail.com")).thenReturn(usuarioAjeno);

        Assertions.assertThrows( NoAutorizadoException.class, ()-> eliminarComentarioService.eliminarComentario(1L,"NUEVO@mail.com"));
        verify(comentarioRepositoryPort,never()).eliminarComentario(1L);

    }

    @Test
    public void AdminPuedeEliminarComentarioAjeno() {
        ComentarioRepositoryPort comentarioRepositoryPort = Mockito.mock(ComentarioRepositoryPort.class);
        UsuarioRepositoryPort usuarioRepositoryPort = Mockito.mock(UsuarioRepositoryPort.class);
        SpringDataComentarioRepository springDataComentarioRepositoryPort = Mockito.mock(SpringDataComentarioRepository.class);

        EliminarComentarioService eliminarComentarioService = new EliminarComentarioService(comentarioRepositoryPort,usuarioRepositoryPort);

        Usuario usuario = new Usuario(10L,"Usuario","mail@mail.com",1,"prueba");
        Usuario usuarioAdmin = new Usuario(11L,"Admin","admin@mail.com",1,"admin");
        usuarioAdmin.setRol(Rol.ADMIN);

        when(springDataComentarioRepositoryPort.existsById(Mockito.anyLong()) ).thenReturn(true);
        when(usuarioRepositoryPort.obtenerUsuario("mail@mail.com")).thenReturn(usuario);
        when(comentarioRepositoryPort.obtenerUsuario(1L)).thenReturn(usuario);
        when(usuarioRepositoryPort.obtenerUsuario("admin@mail.com")).thenReturn(usuarioAdmin);

        Assertions.assertDoesNotThrow( ()-> eliminarComentarioService.eliminarComentario(1L,"admin@mail.com"));
        verify(comentarioRepositoryPort).eliminarComentario(1L);

    }

}
