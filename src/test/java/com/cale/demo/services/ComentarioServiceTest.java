package com.cale.demo.services;

import com.cale.demo.domain.Usuario;
import com.cale.demo.infrastructure.adapter.in.web.dto.request.ComentarioRequestDto;
import com.cale.demo.exepciones.NoAutorizadoException;
import com.cale.demo.exepciones.RecursoNoEncontradoException;
import com.cale.demo.domain.Comentario;
import com.cale.demo.domain.Rol;
import com.cale.demo.repositories.ComentarioRepository;
import com.cale.demo.repositories.UsuarioRepository;
import com.cale.demo.security.JwtService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.util.AssertionErrors.assertEquals;

@ExtendWith(MockitoExtension.class)
public class ComentarioServiceTest {

    /*
    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtService jwtService;
    @Mock
    private ComentarioRepository comentarioRepository;
    @Mock
    private CurrentUserService currentUserService;

    @InjectMocks
    private ComentarioService comentarioService;

    @Test
    void usuarioPuedeEditarComentarioPropio() {
        Usuario usuario = new Usuario();
        usuario.setId(2L);

        Comentario comentario = new Comentario();
        comentario.setComentario("Comentario");
        comentario.setId(1L);
        comentario.setUsuario(usuario);

        ComentarioRequestDto comentarioRequestDto = new ComentarioRequestDto();
        comentarioRequestDto.setComentario("Comentario editado");

        when(currentUserService.getCurrentUser()).thenReturn(usuario);
        when(comentarioRepository.findById(1L)).thenReturn(Optional.of(comentario));

        Assertions.assertDoesNotThrow(()-> comentarioService.editarComentario(1L,comentarioRequestDto));

        ArgumentCaptor<Comentario> captor =
                ArgumentCaptor.forClass(Comentario.class);

        verify(comentarioRepository).save(captor.capture());
        Comentario comentarioGuardado = captor.getValue();

        assertEquals("Los Ids no son iguales",1L, comentarioGuardado.getId());
        assertEquals("Los comentarios no son iguales", "Comentario editado", comentarioGuardado.getComentario());
    }

    @Test
    void usuarioNoPuedeEditarComentarioAjeno(){
        Usuario usuarioAjeno = new Usuario();
        usuarioAjeno.setId(8L);

        Usuario usuario = new Usuario();
        usuario.setId(2L);

        Comentario comentario = new Comentario();
        comentario.setComentario("Comentario");
        comentario.setId(1L);
        comentario.setUsuario(usuario);

        ComentarioRequestDto comentarioRequestDto = new ComentarioRequestDto();
        comentarioRequestDto.setComentario("Comentario editado");

        when(currentUserService.getCurrentUser()).thenReturn(usuarioAjeno);
        when(comentarioRepository.findById(1L)).thenReturn(Optional.of(comentario));

        Assertions.assertThrows(NoAutorizadoException.class, ()-> comentarioService.editarComentario(1L,comentarioRequestDto));
    }

    @Test
    void adminPuedeEditarComentarioAjeno(){
        Usuario usuarioAdmin = new Usuario();
        usuarioAdmin.setId(8L);
        usuarioAdmin.setRol(Rol.ADMIN);

        Usuario usuario = new Usuario();
        usuario.setId(2L);

        Comentario comentario = new Comentario();
        comentario.setComentario("Comentario");
        comentario.setId(1L);
        comentario.setUsuario(usuario);

        ComentarioRequestDto comentarioRequestDto = new ComentarioRequestDto();
        comentarioRequestDto.setComentario("Comentario editado");

        when(currentUserService.getCurrentUser()).thenReturn(usuarioAdmin);
        when(comentarioRepository.findById(1L)).thenReturn(Optional.of(comentario));

        Assertions.assertDoesNotThrow(()-> comentarioService.editarComentario(1L,comentarioRequestDto));

        ArgumentCaptor<Comentario> captor =
                ArgumentCaptor.forClass(Comentario.class);

        verify(comentarioRepository).save(captor.capture());
        Comentario comentarioGuardado = captor.getValue();

        assertEquals("Los Ids no son iguales",1L, comentarioGuardado.getId());
        assertEquals("Los comentarios no son iguales", "Comentario editado", comentarioGuardado.getComentario());
    }

    @Test
    void editarComentarioDebeLanzarExcepcionSiNoExiste() {
        when(comentarioRepository.findById(999L))
                .thenReturn(Optional.empty());

        ComentarioRequestDto comentarioRequestDto = new ComentarioRequestDto();
        comentarioRequestDto.setComentario("Comentario editado");

        Assertions.assertThrows(
                RecursoNoEncontradoException.class,
                () -> comentarioService.editarComentario(999L, comentarioRequestDto)
        );
    }

    @Test
    void usuarioNoPuedeEliminarComentarioAjeno(){
        Usuario usuarioAjeno = new Usuario();
        usuarioAjeno.setId(8L);

        Usuario usuario = new Usuario();
        usuario.setId(2L);

        Comentario comentario = new Comentario();
        comentario.setComentario("Comentario");
        comentario.setId(1L);
        comentario.setUsuario(usuario);

        when(currentUserService.getCurrentUser()).thenReturn(usuarioAjeno);
        when(comentarioRepository.findById(1L)).thenReturn(Optional.of(comentario));

        Assertions.assertThrows(NoAutorizadoException.class, ()-> comentarioService.eliminarComentario(1L));
        verify(comentarioRepository,never()).deleteById(1L);
    }

    @Test
    void adminPuedeEliminarComentarioAjeno(){
        Usuario admin = new Usuario();
        admin.setId(8L);
        admin.setRol(Rol.ADMIN);

        Usuario usuario = new Usuario();
        usuario.setId(2L);

        Comentario comentario = new Comentario();
        comentario.setComentario("Comentario");
        comentario.setId(1L);
        comentario.setUsuario(usuario);

        when(currentUserService.getCurrentUser()).thenReturn(admin);
        when(comentarioRepository.findById(1L)).thenReturn(Optional.of(comentario));

        Assertions.assertDoesNotThrow(()-> comentarioService.eliminarComentario(1L));
        verify(comentarioRepository).deleteById(1L);
    }

     */
}
