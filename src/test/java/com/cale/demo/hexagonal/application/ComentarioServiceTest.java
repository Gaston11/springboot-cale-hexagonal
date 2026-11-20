package com.cale.demo.hexagonal.application;

import com.cale.demo.application.port.out.comentario.ComentarioRepositoryPort;
import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.application.service.comentario.ActualizarComentarioService;
import com.cale.demo.application.service.comentario.EliminarComentarioService;
import com.cale.demo.domain.*;
import com.cale.demo.excepciones.NoAutorizadoException;
import com.cale.demo.infrastructure.adapter.in.web.dto.request.ComentarioRequestDto;
import com.cale.demo.infrastructure.persistence.entity.comentario.SpringDataComentarioRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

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
        when(usuarioRepositoryPort.obtenerUsuarioPorMail("mail@mail.com")).thenReturn(Optional.of(usuario));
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
        when(usuarioRepositoryPort.obtenerUsuarioPorMail("mail@mail.com")).thenReturn(Optional.of(usuario));
        when(comentarioRepositoryPort.obtenerUsuario(1L)).thenReturn(usuario);
        when(usuarioRepositoryPort.obtenerUsuarioPorMail("NUEVO@mail.com")).thenReturn(Optional.of(usuarioAjeno));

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
        when(usuarioRepositoryPort.obtenerUsuarioPorMail("mail@mail.com")).thenReturn(Optional.of(usuario));
        when(comentarioRepositoryPort.obtenerUsuario(1L)).thenReturn(usuario);
        when(usuarioRepositoryPort.obtenerUsuarioPorMail("admin@mail.com")).thenReturn(Optional.of(usuarioAdmin));

        Assertions.assertDoesNotThrow( ()-> eliminarComentarioService.eliminarComentario(1L,"admin@mail.com"));
        verify(comentarioRepositoryPort).eliminarComentario(1L);

    }

    @Test
    public void usuarioPuedeEditarComentarioPropio() {
        ComentarioRepositoryPort comentarioRepositoryPort = Mockito.mock(ComentarioRepositoryPort.class);
        UsuarioRepositoryPort usuarioRepositoryPort = Mockito.mock(UsuarioRepositoryPort.class);
        SpringDataComentarioRepository springDataComentarioRepositoryPort = Mockito.mock(SpringDataComentarioRepository.class);

        ActualizarComentarioService actualizarComentarioService = new ActualizarComentarioService(comentarioRepositoryPort,usuarioRepositoryPort);

        Usuario usuario = new Usuario(10L,"Usuario","mail@mail.com",1,"prueba");
        ComentarioRequestDto comentarioRequestDto = new ComentarioRequestDto();
        comentarioRequestDto.setComentario("Comentario Actualizado");

        Categoria categoria = new Categoria("java");

        Set<Categoria> categorias = new HashSet<>();
        categorias.add(categoria);

        Post post = new Post("titulo","descripción",usuario,categorias);
        Comentario comentario = new Comentario(1L,"Comentario Actualizado",usuario,post);

        when(springDataComentarioRepositoryPort.existsById(Mockito.anyLong()) ).thenReturn(true);
        when(usuarioRepositoryPort.obtenerUsuarioPorMail("mail@mail.com")).thenReturn(Optional.of(usuario));
        when(comentarioRepositoryPort.obtenerUsuario(1L)).thenReturn(usuario);
        when(comentarioRepositoryPort.editarComentario(comentarioRequestDto.getComentario(),1L)).thenReturn(comentario);

        Comentario comentarioActual = actualizarComentarioService.editarComentario(1L,comentarioRequestDto.getComentario(),"mail@mail.com");
        verify(comentarioRepositoryPort).editarComentario(comentarioRequestDto.getComentario(),1L);

        Assertions.assertEquals("Comentario Actualizado",comentarioActual.getComentario());
        Assertions.assertEquals(usuario,comentarioActual.getUsuario());

    }

    @Test
    public void usuarioNoPuedeEditarComentarioAjeno() {
        ComentarioRepositoryPort comentarioRepositoryPort = Mockito.mock(ComentarioRepositoryPort.class);
        UsuarioRepositoryPort usuarioRepositoryPort = Mockito.mock(UsuarioRepositoryPort.class);
        SpringDataComentarioRepository springDataComentarioRepositoryPort = Mockito.mock(SpringDataComentarioRepository.class);

        ActualizarComentarioService actualizarComentarioService = new ActualizarComentarioService(comentarioRepositoryPort,usuarioRepositoryPort);

        Usuario usuario = new Usuario(10L,"Usuario","mail@mail.com",1,"prueba");
        Usuario usuarioAjeno = new Usuario(20L,"Ajeno","AJENO@mail.com",1,"otro");

        ComentarioRequestDto comentarioRequestDto = new ComentarioRequestDto();
        comentarioRequestDto.setComentario("Comentario Actualizado");


        when(springDataComentarioRepositoryPort.existsById(Mockito.anyLong()) ).thenReturn(true);
        when(usuarioRepositoryPort.obtenerUsuarioPorMail("mail@mail.com")).thenReturn(Optional.of(usuario));
        when(usuarioRepositoryPort.obtenerUsuarioPorMail("AJENO@mail.com")).thenReturn(Optional.of(usuarioAjeno));
        when(comentarioRepositoryPort.obtenerUsuario(1L)).thenReturn(usuario);

        Assertions.assertThrows(NoAutorizadoException.class, () -> actualizarComentarioService.editarComentario(1L,comentarioRequestDto.getComentario(),
                "AJENO@mail.com"));

        verify(comentarioRepositoryPort,never()).editarComentario(comentarioRequestDto.getComentario(),1L);


    }

    @Test
    public void usuarioAdminPuedeEditarComentarioAjeno() {
        ComentarioRepositoryPort comentarioRepositoryPort = Mockito.mock(ComentarioRepositoryPort.class);
        UsuarioRepositoryPort usuarioRepositoryPort = Mockito.mock(UsuarioRepositoryPort.class);
        SpringDataComentarioRepository springDataComentarioRepositoryPort = Mockito.mock(SpringDataComentarioRepository.class);

        ActualizarComentarioService actualizarComentarioService = new ActualizarComentarioService(comentarioRepositoryPort,usuarioRepositoryPort);

        Usuario usuario = new Usuario(10L,"Usuario","mail@mail.com",1,"prueba");
        Usuario usuarioAdmin = new Usuario(10L,"Admin","ADMIN@mail.com",1,"prueba");
        usuarioAdmin.setRol(Rol.ADMIN);
        ComentarioRequestDto comentarioRequestDto = new ComentarioRequestDto();
        comentarioRequestDto.setComentario("Comentario Actualizado");

        Categoria categoria = new Categoria("java");

        Set<Categoria> categorias = new HashSet<>();
        categorias.add(categoria);

        Post post = new Post("titulo","descripción",usuario,categorias);
        Comentario comentario = new Comentario(1L,"Comentario Actualizado",usuario,post);

        when(springDataComentarioRepositoryPort.existsById(Mockito.anyLong()) ).thenReturn(true);
        when(usuarioRepositoryPort.obtenerUsuarioPorMail("mail@mail.com")).thenReturn(Optional.of(usuario));
        when(usuarioRepositoryPort.obtenerUsuarioPorMail("ADMIN@mail.com")).thenReturn(Optional.of(usuarioAdmin));
        when(comentarioRepositoryPort.obtenerUsuario(1L)).thenReturn(usuario);
        when(comentarioRepositoryPort.editarComentario(comentarioRequestDto.getComentario(),1L)).thenReturn(comentario);

        Comentario comentarioActual = actualizarComentarioService.editarComentario(1L,comentarioRequestDto.getComentario(),"ADMIN@mail.com");
        verify(comentarioRepositoryPort).editarComentario(comentarioRequestDto.getComentario(),1L);

        Assertions.assertEquals("Comentario Actualizado",comentarioActual.getComentario());
        Assertions.assertEquals(usuario,comentarioActual.getUsuario());
    }

}
