package com.cale.demo.application.service.post;

import com.cale.demo.application.port.in.post.CrearComentarioCommand;
import com.cale.demo.application.port.in.post.CrearComentarioUseCase;
import com.cale.demo.application.port.out.comentario.ComentarioRepositoryPort;
import com.cale.demo.application.port.out.post.PostRepositoryPort;
import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.domain.Comentario;
import com.cale.demo.domain.Usuario;
import com.cale.demo.excepciones.RecursoNoEncontradoException;
import org.springframework.stereotype.Service;


@Service
public class CrearComentarioService implements CrearComentarioUseCase {

    final ComentarioRepositoryPort comentarioRepositoryPort;
    final UsuarioRepositoryPort usuarioRepositoryPort;
    final PostRepositoryPort postRepositoryPort;

    public CrearComentarioService(ComentarioRepositoryPort comentarioRepositoryPort,
                                  UsuarioRepositoryPort usuarioRepositoryPort,
                                  PostRepositoryPort postRepositoryPort) {
        this.comentarioRepositoryPort = comentarioRepositoryPort;
        this.usuarioRepositoryPort = usuarioRepositoryPort;
        this.postRepositoryPort = postRepositoryPort;
    }

    @Override
    public Comentario crearComentario(
            Long id,
            CrearComentarioCommand command,
            String email) {

        Usuario usuario = usuarioRepositoryPort
                .obtenerUsuarioPorMail(email)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException("Usuario no encontrado"));

        return postRepositoryPort.crearComentario(
                id,
                command.getComentario(),
                usuario
        );
    }
}
