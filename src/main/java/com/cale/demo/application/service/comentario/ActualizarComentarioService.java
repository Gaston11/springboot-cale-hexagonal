package com.cale.demo.application.service.comentario;

import com.cale.demo.application.port.in.comentario.ActualizarComentarioUseCase;
import com.cale.demo.application.port.out.comentario.ComentarioRepositoryPort;
import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.domain.Comentario;
import com.cale.demo.domain.Rol;
import com.cale.demo.domain.Usuario;
import com.cale.demo.application.excepciones.NoAutorizadoException;
import org.springframework.stereotype.Service;


@Service
public class ActualizarComentarioService implements ActualizarComentarioUseCase {

    final ComentarioRepositoryPort comentarioRepositoryPort;
    final UsuarioRepositoryPort usuarioRepositoryPort;

    public ActualizarComentarioService(ComentarioRepositoryPort comentarioRepositoryPort, UsuarioRepositoryPort usuarioRepositoryPort) {
        this.comentarioRepositoryPort = comentarioRepositoryPort;
        this.usuarioRepositoryPort = usuarioRepositoryPort;
    }

    @Override
    public Comentario editarComentario(long id, String comentario, String email) {
        Usuario usuarioActual = usuarioRepositoryPort.obtenerUsuarioPorMail(email)
                .orElseThrow(() -> new NoAutorizadoException(
                        "Usuario no encontrado"
                ));
        Usuario usuarioDeComentario = comentarioRepositoryPort.obtenerAutorDelComentario(id);

        boolean esPropietario = usuarioActual.getId().equals(usuarioDeComentario.getId());
        boolean esAdmin = usuarioActual.getRol() == Rol.ADMIN;

        if (!esPropietario && !esAdmin) {
            throw new NoAutorizadoException(
                    "No autorizado a editar comentario"
            );
        }

        return this.comentarioRepositoryPort.editarComentario(comentario,id);
    }
}
