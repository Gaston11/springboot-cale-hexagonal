package com.cale.demo.infrastructure.adapter.out;

import com.cale.demo.application.pagination.PageQuery;
import com.cale.demo.application.pagination.PageResult;
import com.cale.demo.domain.Rol;
import com.cale.demo.domain.Usuario;
import com.cale.demo.application.excepciones.RecursoNoEncontradoException;
import com.cale.demo.infrastructure.adapter.in.web.dto.request.RegisterRequest;
import com.cale.demo.infrastructure.persistence.entity.comentario.SpringDataComentarioRepository;
import com.cale.demo.infrastructure.persistence.entity.post.SpringDataPostRepository;
import com.cale.demo.infrastructure.persistence.entity.usuario.SpringDataUsuarioRepository;
import com.cale.demo.infrastructure.persistence.entity.usuario.UsuarioJPAEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioRepositoryAdapterTest {

    @Mock
    private SpringDataUsuarioRepository usuarioRepository;

    @Mock
    private SpringDataComentarioRepository  comentarioRepository;

    @Mock
    private SpringDataPostRepository  postRepository;

    @InjectMocks
    private UsuarioRepositoryAdapter adapter;

    @Test
    void deberiaObtenerUsuarioPorMailCorrectamente() {

        UsuarioJPAEntity usuarioEntity = new UsuarioJPAEntity();
        usuarioEntity.setId(1L);
        usuarioEntity.setNombre("Juan");
        usuarioEntity.setApellido("Perez");
        usuarioEntity.setEmail("juan@mail.com");
        usuarioEntity.setPrioridad(10);
        usuarioEntity.setRol(Rol.USER);
        usuarioEntity.setPassword("passwordCodificada");

        when(usuarioRepository.findByEmail("juan@mail.com"))
                .thenReturn(usuarioEntity);

        Optional<Usuario> resultado =
                adapter.obtenerUsuarioPorMail("juan@mail.com");

        assertTrue(resultado.isPresent());

        Usuario usuario = resultado.get();

        assertEquals(1L, usuario.getId());
        assertEquals("Juan", usuario.getNombre());
        assertEquals("Perez", usuario.getApellido());
        assertEquals("juan@mail.com", usuario.getEmail());
        assertEquals(10, usuario.getPrioridad());
        assertEquals(Rol.USER, usuario.getRol());
        assertEquals("passwordCodificada", usuario.getPassword());

        verify(usuarioRepository).findByEmail("juan@mail.com");
    }

    @Test
    void deberiaRetornarOptionalVacioCuandoUsuarioNoExiste() {

        when(usuarioRepository.findByEmail("inexistente@mail.com"))
                .thenReturn(null);

        Optional<Usuario> resultado =
                adapter.obtenerUsuarioPorMail("inexistente@mail.com");

        assertTrue(resultado.isEmpty());

        verify(usuarioRepository).findByEmail("inexistente@mail.com");
    }

    @Test
    void deberiaObtenerUsuarioPorIdCorrectamente() {

        UsuarioJPAEntity usuarioEntity = new UsuarioJPAEntity();
        usuarioEntity.setId(1L);
        usuarioEntity.setNombre("Juan");
        usuarioEntity.setApellido("Perez");
        usuarioEntity.setEmail("juan@mail.com");
        usuarioEntity.setPrioridad(10);

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuarioEntity));

        Usuario resultado = adapter.obtenerUsuarioPorId(1L);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        assertEquals("Juan", resultado.getNombre());
        assertEquals("Perez", resultado.getApellido());
        assertEquals("juan@mail.com", resultado.getEmail());
        assertEquals(10, resultado.getPrioridad());

        verify(usuarioRepository).findById(1L);
    }

    @Test
    void deberiaLanzarExcepcionCuandoUsuarioNoExiste() {

        when(usuarioRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                RecursoNoEncontradoException.class,
                () -> adapter.obtenerUsuarioPorId(99L)
        );

        verify(usuarioRepository).findById(99L);
    }

    @Test
    void deberiaObtenerTodosLosUsuariosCorrectamente() {

        UsuarioJPAEntity juan = new UsuarioJPAEntity();
        juan.setId(1L);
        juan.setNombre("Juan");
        juan.setApellido("Perez");
        juan.setEmail("juan@mail.com");
        juan.setPrioridad(10);

        UsuarioJPAEntity pedro = new UsuarioJPAEntity();
        pedro.setId(2L);
        pedro.setNombre("Pedro");
        pedro.setApellido("Gomez");
        pedro.setEmail("pedro@mail.com");
        pedro.setPrioridad(5);

        PageQuery pageQuery = new PageQuery(0, 10);

        PageResult<UsuarioJPAEntity> pageResult = new PageResult<>(
                List.of(juan,pedro),
                0,
                10,
                1L,
                1
        );

        Pageable pageable = PageRequest.of(0, 10);

        Page<UsuarioJPAEntity> paginaUsuarios =
                new PageImpl<>(List.of(juan, pedro), pageable, 2);

        when(usuarioRepository.findAll(pageable))
                .thenReturn(paginaUsuarios);

        PageResult<Usuario> resultado =
                adapter.obtenerUsuarios(pageQuery);

        assertNotNull(resultado);
        assertEquals(2, resultado.getTotalElements());

        assertEquals("Juan", resultado.getContent().get(0).getNombre());
        assertEquals("Pedro", resultado.getContent().get(1).getNombre());

        assertEquals(1L, resultado.getContent().get(0).getId());
        assertEquals(2L, resultado.getContent().get(1).getId());

        verify(usuarioRepository).findAll(pageable);
    }

    @Test
    void deberiaObtenerUsuariosPorPrioridadCorrectamente() {

        UsuarioJPAEntity juan = new UsuarioJPAEntity();
        juan.setId(1L);
        juan.setNombre("Juan");
        juan.setApellido("Perez");
        juan.setEmail("juan@mail.com");
        juan.setPrioridad(5);

        UsuarioJPAEntity pedro = new UsuarioJPAEntity();
        pedro.setId(2L);
        pedro.setNombre("Pedro");
        pedro.setApellido("Gomez");
        pedro.setEmail("pedro@mail.com");
        pedro.setPrioridad(5);

        when(usuarioRepository.findByPrioridad(5))
                .thenReturn(List.of(juan, pedro));

        List<Usuario> resultado =
                adapter.obtenerUsuariosPorPrioridad(5);

        assertEquals(2, resultado.size());

        assertEquals("Juan", resultado.get(0).getNombre());
        assertEquals("Pedro", resultado.get(1).getNombre());

        assertEquals(5, resultado.get(0).getPrioridad());
        assertEquals(5, resultado.get(1).getPrioridad());

        verify(usuarioRepository).findByPrioridad(5);
    }

    @Test
    void deberiaEliminarUsuarioCorrectamente() {

        when(usuarioRepository.existsById(1L)).thenReturn(true);

        adapter.eliminarUsuario(1L);

        InOrder inOrder = inOrder(
                usuarioRepository,
                comentarioRepository,
                postRepository
        );

        inOrder.verify(usuarioRepository).existsById(1L);
        inOrder.verify(comentarioRepository).deleteByUsuarioId(1L);
        inOrder.verify(comentarioRepository).deleteByPost_Usuario_Id(1L);
        inOrder.verify(postRepository).deleteByUsuarioId(1L);
        inOrder.verify(usuarioRepository).deleteById(1L);
    }

    @Test
    void deberiaLanzarExcepcionAlEliminarUsuarioInexistente() {

        when(usuarioRepository.existsById(99L)).thenReturn(false);

        assertThrows(
                RecursoNoEncontradoException.class,
                () -> adapter.eliminarUsuario(99L)
        );

        verify(usuarioRepository).existsById(99L);

        verify(comentarioRepository, never()).deleteByUsuarioId(anyLong());
        verify(comentarioRepository, never()).deleteByPost_Usuario_Id(anyLong());
        verify(postRepository, never()).deleteByUsuarioId(anyLong());
        verify(usuarioRepository, never()).deleteById(anyLong());
    }

    @Test
    void deberiaActualizarPrioridadCorrectamente() {

        UsuarioJPAEntity usuarioEntity = new UsuarioJPAEntity();
        usuarioEntity.setId(1L);
        usuarioEntity.setNombre("Juan");
        usuarioEntity.setApellido("Perez");
        usuarioEntity.setEmail("juan@mail.com");
        usuarioEntity.setPrioridad(10);

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuarioEntity));

        when(usuarioRepository.save(any(UsuarioJPAEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Usuario resultado = adapter.actualizarPrioridad(1L, 5);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        assertEquals("Juan", resultado.getNombre());
        assertEquals(5, resultado.getPrioridad());

        verify(usuarioRepository).findById(1L);
        verify(usuarioRepository).save(usuarioEntity);
    }

    @Test
    void deberiaLanzarExcepcionAlActualizarPrioridadDeUsuarioInexistente() {

        when(usuarioRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                RecursoNoEncontradoException.class,
                () -> adapter.actualizarPrioridad(99L, 5)
        );

        verify(usuarioRepository).findById(99L);
        verify(usuarioRepository, never()).save(any(UsuarioJPAEntity.class));
    }

    @Test
    void deberiaGuardarUsuarioCorrectamente() {

        RegisterRequest request = new RegisterRequest();
        request.setNombre("Carlos");
        request.setApellido("Lopez");
        request.setEmail("carlos@mail.com");
        request.setPassword("passwordCodificada");

        Usuario usuario = new Usuario(
                null,
                request.getNombre(),
                request.getEmail(),
                10,
                request.getApellido()
        );
        usuario.setPassword(request.getPassword());
        usuario.setRol(Rol.USER);

        when(usuarioRepository.save(any(UsuarioJPAEntity.class)))
                .thenAnswer(invocation -> {
                    UsuarioJPAEntity entity = invocation.getArgument(0);
                    entity.setId(10L);
                    return entity;
                });

        Usuario resultado = adapter.guardar(usuario);

        ArgumentCaptor<UsuarioJPAEntity> captor =
                ArgumentCaptor.forClass(UsuarioJPAEntity.class);

        verify(usuarioRepository).save(captor.capture());

        UsuarioJPAEntity usuarioGuardado = captor.getValue();

        assertEquals("Carlos", usuarioGuardado.getNombre());
        assertEquals("Lopez", usuarioGuardado.getApellido());
        assertEquals("carlos@mail.com", usuarioGuardado.getEmail());
        assertEquals("passwordCodificada", usuarioGuardado.getPassword());
        assertEquals(Rol.USER, usuarioGuardado.getRol());
        assertEquals(10, usuarioGuardado.getPrioridad());

        assertEquals(10L, resultado.getId());
        assertEquals("Carlos", resultado.getNombre());
        assertEquals("carlos@mail.com", resultado.getEmail());
        assertEquals(10, resultado.getPrioridad());
    }
}