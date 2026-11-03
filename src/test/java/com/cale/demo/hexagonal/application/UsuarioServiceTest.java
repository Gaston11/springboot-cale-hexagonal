package com.cale.demo.hexagonal.application;

import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.application.service.usuario.ObtenerUsuarioService;
import com.cale.demo.application.service.usuario.ObtenerUsuariosService;
import com.cale.demo.domain.Usuario;
import com.cale.demo.exepciones.RecursoNoEncontradoException;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.PageResponse;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.when;

public class UsuarioServiceTest {

    @Test
    public void obtenerUsuarios(){

        UsuarioRepositoryPort usuarioRepositoryPort = Mockito.mock(UsuarioRepositoryPort.class);
        ObtenerUsuariosService  obtenerUsuariosService = new ObtenerUsuariosService(usuarioRepositoryPort);

        Usuario usuario = new Usuario(1L,"Gastón","gaston@mail.com",1,"apellido");
        List<Usuario> usuarios = new ArrayList<>();
        usuarios.add(usuario);
        Pageable pageable = PageRequest.of(0, 1);

        PageResponse<Usuario> usuariosPageResponse = new PageResponse<>();
        usuariosPageResponse.setContenido(usuarios);

        when(usuarioRepositoryPort.obtenerUsuarios(pageable)).thenReturn(usuariosPageResponse);

        PageResponse<Usuario> pageResponse = obtenerUsuariosService.obtenerUsuarios(pageable);

        Assertions.assertNotNull(pageResponse);
        Assertions.assertEquals(0,pageResponse.getPaginaActual());

        //Assertions.assertEquals(1,pageResponse.getTamanioPagina());
        //Assertions.assertEquals(1,pageResponse.getTotalElementos());
        //Assertions.assertEquals(1,pageResponse.getTotalPaginas());

        Assertions.assertEquals(1,pageResponse.getContenido().size());
        Assertions.assertEquals(1L,pageResponse.getContenido().getFirst().getId());
        Assertions.assertEquals("Gastón",pageResponse.getContenido().getFirst().getNombre());
        Assertions.assertEquals("apellido",pageResponse.getContenido().getFirst().getApellido());

    }

    @Test
    public void obtenerUsuarioPorId(){
        UsuarioRepositoryPort usuarioRepositoryPort = Mockito.mock(UsuarioRepositoryPort.class);

        ObtenerUsuarioService obtenerUsuarioService = new ObtenerUsuarioService(usuarioRepositoryPort);

        Usuario usuario = new Usuario(1L,"Gastón","gaston@mail.com",1,"apellido");

        when(usuarioRepositoryPort.obtenerUsuarioPorId(1L)).thenReturn(usuario);

        Usuario usuarioActual = obtenerUsuarioService.obtenerPorId(1L);
        Assertions.assertNotNull(usuarioActual);
        Assertions.assertEquals(1L,usuarioActual.getId());
        Assertions.assertEquals("Gastón",usuarioActual.getNombre());
        Assertions.assertEquals("apellido",usuarioActual.getApellido());
        Assertions.assertEquals("gaston@mail.com",usuarioActual.getEmail());

    }

    @Test
    public void obtenerUsuarioPorIdLanzaExcepcionSiNoExiste(){
        UsuarioRepositoryPort usuarioRepositoryPort = Mockito.mock(UsuarioRepositoryPort.class);

        ObtenerUsuarioService obtenerUsuarioService = new ObtenerUsuarioService(usuarioRepositoryPort);

        when(usuarioRepositoryPort.obtenerUsuarioPorId(1L)).thenThrow(RecursoNoEncontradoException.class);

        Assertions.assertThrows( RecursoNoEncontradoException.class, ()-> obtenerUsuarioService.obtenerPorId(1L));
    }
}
