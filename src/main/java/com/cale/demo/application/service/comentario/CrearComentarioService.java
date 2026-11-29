package com.cale.demo.application.service.comentario;

import com.cale.demo.application.port.in.comentario.CrearComentarioUseCase;
import com.cale.demo.application.port.out.comentario.ComentarioRepositoryPort;
import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.domain.Comentario;
import com.cale.demo.domain.Usuario;
import com.cale.demo.application.excepciones.RecursoNoEncontradoException;
import org.springframework.stereotype.Service;


@Service
public class CrearComentarioService implements CrearComentarioUseCase {

    final ComentarioRepositoryPort comentarioRepositoryPort;
    final UsuarioRepositoryPort usuarioRepositoryPort;

    public CrearComentarioService(ComentarioRepositoryPort comentarioRepositoryPort,
                                  UsuarioRepositoryPort usuarioRepositoryPort) {
        this.comentarioRepositoryPort = comentarioRepositoryPort;
        this.usuarioRepositoryPort = usuarioRepositoryPort;
    }

    @Override
    public Comentario crearComentario(
            Long id,
            String comentario,
            String email) {

        Usuario usuario = usuarioRepositoryPort
                .obtenerUsuarioPorMail(email)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException("Usuario no encontrado"));

        return comentarioRepositoryPort.crearComentario(
                id,
                comentario,
                usuario
        );
    }
}
