
package com.cale.demo.application.service.comentario;

import com.cale.demo.application.port.out.comentario.ComentarioRepositoryPort;
import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.domain.Comentario;
import com.cale.demo.domain.Usuario;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CrearComentarioServiceTest {

    @Mock
    private ComentarioRepositoryPort comentarioRepositoryPort;

    @Mock
    private UsuarioRepositoryPort usuarioRepositoryPort;

    @Mock
    private Usuario usuario;

    @Mock
    private Comentario comentario;

    @InjectMocks
    private CrearComentarioService crearComentarioService;

    @Test
    void crearComentarioValido() {
        when(usuarioRepositoryPort.obtenerUsuarioPorMail("mail@mail.com"))
                .thenReturn(Optional.of(usuario));

        when(comentarioRepositoryPort.crearComentario(
                1L, "Muy bueno!!!", usuario
        )).thenReturn(comentario);

        Comentario resultado = crearComentarioService.crearComentario(
                1L, "Muy bueno!!!", "mail@mail.com"
        );

        assertNotNull(resultado);

        verify(usuarioRepositoryPort)
                .obtenerUsuarioPorMail("mail@mail.com");

        verify(comentarioRepositoryPort)
                .crearComentario(1L, "Muy bueno!!!", usuario);
    }
}
