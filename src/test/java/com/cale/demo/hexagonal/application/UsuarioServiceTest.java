package com.cale.demo.hexagonal.application;

import com.cale.demo.application.pagination.PageQuery;
import com.cale.demo.application.pagination.PageResult;
import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.application.service.usuario.*;
import com.cale.demo.domain.Rol;
import com.cale.demo.domain.Usuario;
import com.cale.demo.excepciones.NoAutorizadoException;
import com.cale.demo.excepciones.RecursoNoEncontradoException;
import com.cale.demo.infrastructure.adapter.in.web.dto.request.PrioridadRequest;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.PageResponse;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.UsuarioResponseDto;
import com.cale.demo.infrastructure.adapter.out.UsuarioRepositoryAdapter;
import com.cale.demo.infrastructure.persistence.entity.usuario.SpringDataUsuarioRepository;
import com.cale.demo.infrastructure.persistence.entity.usuario.UsuarioJPAEntity;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;

public class UsuarioServiceTest {

    @Test
    public void obtenerUsuarios(){

        UsuarioRepositoryPort usuarioRepositoryPort = Mockito.mock(UsuarioRepositoryPort.class);
        ObtenerUsuariosService  obtenerUsuariosService = new ObtenerUsuariosService(usuarioRepositoryPort);

        Usuario usuario = new Usuario(1L,"Gastón","gaston@mail.com",1,"apellido");
        List<Usuario> usuarios = new ArrayList<>();
        usuarios.add(usuario);

        PageQuery pageQuery = new PageQuery(0, 10);

        PageResult<Usuario> pageResult = new PageResult<>(
                List.of(usuario),
                0,
                10,
                1L,
                1
        );

        Pageable pageable = PageRequest.of(0, 1);

        PageResponse<Usuario> usuariosPageResponse = new PageResponse<>();
        usuariosPageResponse.setContenido(usuarios);

        when(usuarioRepositoryPort.obtenerUsuarios(pageQuery)).thenReturn(pageResult);

        PageResult<Usuario> pageResponse = obtenerUsuariosService.obtenerUsuarios(pageQuery);

        Assertions.assertNotNull(pageResponse);
        Assertions.assertEquals(1,pageResponse.getContent().size());

        Assertions.assertEquals(1,pageResponse.getTotalPages());
        Assertions.assertEquals(1,pageResponse.getTotalElements());
        Assertions.assertEquals(10,pageResponse.getSize());

        Assertions.assertEquals(1L,pageResponse.getContent().getFirst().getId());
        Assertions.assertEquals("Gastón",pageResponse.getContent().getFirst().getNombre());
        Assertions.assertEquals("apellido",pageResponse.getContent().getFirst().getApellido());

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

    @Test
    public void obtenerUsuariosPorPrioridad(){
        UsuarioRepositoryPort usuarioRepositoryPort = Mockito.mock(UsuarioRepositoryPort.class);

        ObtenerUsuariosPorPrioridadService obtenerUsuariosPorPrioridadService = new ObtenerUsuariosPorPrioridadService(usuarioRepositoryPort);

        Usuario usuario1 = new Usuario(1L,"uno","uno@mail.com",1,"apellido1");
        Usuario usuario2 = new Usuario(2L,"dos","dos@mail.com",2,"apellido2");

        List<Usuario> usuarios1 = new ArrayList<>();
        List<Usuario> usuarios2 = new ArrayList<>();
        usuarios1.add(usuario1);
        usuarios2.add(usuario2);

        when(usuarioRepositoryPort.obtenerUsuariosPorPrioridad(1)).thenReturn(usuarios1);
        when(usuarioRepositoryPort.obtenerUsuariosPorPrioridad(2)).thenReturn(usuarios2);

        List<Usuario> usuarioResponse1 = new ArrayList<>();
        List<Usuario> usuarioResponse2 = new ArrayList<>();

        usuarioResponse1 = obtenerUsuariosPorPrioridadService.obtenerUsuariosPorPrioridad(1);
        usuarioResponse2 = obtenerUsuariosPorPrioridadService.obtenerUsuariosPorPrioridad(2);

        Assertions.assertNotNull(usuarioResponse1);
        Assertions.assertNotNull(usuarioResponse2);
        Assertions.assertEquals(1,usuarioResponse1.size());
        Assertions.assertEquals(1,usuarioResponse2.size());
        Assertions.assertEquals(1,usuarioResponse1.get(0).getPrioridad());
        Assertions.assertEquals(2,usuarioResponse2.get(0).getPrioridad());
    }

    @Test
    public void adminPuedeEliminarUsuarioCorrectamente(){
        UsuarioRepositoryPort usuarioRepositoryPort = Mockito.mock(UsuarioRepositoryPort.class);
        EliminarUsuarioService eliminarUsuarioService = new EliminarUsuarioService(usuarioRepositoryPort);

        String email = "admin@mail.com";
        Usuario usuarioAdmin = new Usuario(10L,"admin",email,1,"apellido");
        usuarioAdmin.setRol(Rol.ADMIN);

        when(usuarioRepositoryPort.obtenerUsuarioPorMail(email)).thenReturn(Optional.of(usuarioAdmin));
        Assertions.assertDoesNotThrow(()->eliminarUsuarioService.eliminarUsuario(1L, email));
        verify(usuarioRepositoryPort).eliminarUsuario(1L);

    }


    @Test
    public void eliminarUsuarioLlamaAlRepositorio() {

        UsuarioRepositoryPort port = Mockito.mock(UsuarioRepositoryPort.class);

        EliminarUsuarioService service = new EliminarUsuarioService(port);

        String email = "admim@mail.com";
        Usuario usuario = new Usuario(10L,"admim",email,1,"apellido");
        usuario.setRol(Rol.ADMIN);

        when(port.obtenerUsuarioPorMail(email)).thenReturn(Optional.of(usuario));
        service.eliminarUsuario(1L, email);

        verify(port).eliminarUsuario(1L);
    }


    @Test
    public void eliminarUsuarioLanzaExcepcionSiNoExiste() {

        SpringDataUsuarioRepository repository = Mockito.mock(SpringDataUsuarioRepository.class);
        UsuarioRepositoryPort port = Mockito.mock(UsuarioRepositoryPort.class);
        UsuarioRepositoryAdapter adapter = new UsuarioRepositoryAdapter(repository);

        String email = "admin@mail.com";
        //Usuario usuarioAdmin = new Usuario(10L,"admin",email,1,"apellido");

        UsuarioJPAEntity usuarioJPAEntity = new UsuarioJPAEntity();
        usuarioJPAEntity.setId(10L);
        usuarioJPAEntity.setRol(Rol.ADMIN);
        usuarioJPAEntity.setEmail(email);

        when(repository.existsById(1L)).thenReturn(false);
        when(repository.findByEmail(email)).thenReturn(usuarioJPAEntity);

        Assertions.assertThrows(RecursoNoEncontradoException.class,
                () -> adapter.eliminarUsuario(1L)
        );

        verify(repository, never()).deleteById(1L);
    }

    @Test
    public void adminPuedeActualizarPrioridadCorrectamente() {
        UsuarioRepositoryPort port = Mockito.mock(UsuarioRepositoryPort.class);
        ActualizarPrioridadService actualizarPrioridadService = new ActualizarPrioridadService(port);

        String email = "admin@admin.com";
        Usuario usuarioAdmin = new Usuario(10L,"admin",email,1,"apellido");
        usuarioAdmin.setRol(Rol.ADMIN);

        Usuario usuario = new Usuario(1L,"nombre","otro@mail.com",1,"otro");
        Usuario usuarioActualizado = new Usuario(1L,"nombre","otro@mail.com",3,"otro");

        PrioridadRequest prioridadRequest = new PrioridadRequest();
        prioridadRequest.setPrioridad(3);

        when(port.obtenerUsuarioPorMail(email)).thenReturn(Optional.of(usuarioAdmin));
        when(port.obtenerUsuarioPorId(1L)).thenReturn(usuario);
        when(port.actualizarPrioridad(1L,prioridadRequest.getPrioridad())).thenReturn(usuarioActualizado);

        UsuarioResponseDto usuarioResponseDto = actualizarPrioridadService.actualizarPrioridad(1L,prioridadRequest,email);

        Assertions.assertEquals(1L,usuarioResponseDto.getId());
        Assertions.assertEquals("nombre",usuarioResponseDto.getNombre());

    }

    @Test
    public void usuarioNoPuedeActualizarPrioridad() {
        UsuarioRepositoryPort port = Mockito.mock(UsuarioRepositoryPort.class);
        ActualizarPrioridadService actualizarPrioridadService = new ActualizarPrioridadService(port);

        String email = "user@user.com";
        Usuario usuarioActual = new Usuario(10L,"user",email,1,"apellido");

        Usuario usuario = new Usuario(1L,"nombre","otro@mail.com",1,"otro");

        PrioridadRequest prioridadRequest = new PrioridadRequest();
        prioridadRequest.setPrioridad(3);

        when(port.obtenerUsuarioPorMail(email)).thenReturn(Optional.of(usuarioActual));
        when(port.obtenerUsuarioPorId(1L)).thenReturn(usuario);

        Assertions.assertThrows(NoAutorizadoException.class, ()-> actualizarPrioridadService.actualizarPrioridad(1L,prioridadRequest,email));
        verify(port,never()).actualizarPrioridad(1L,prioridadRequest.getPrioridad());

    }



}
