package com.cale.demo.application.service.comentario;

import com.cale.demo.application.port.in.comentario.EliminarComentarioUseCase;
import com.cale.demo.application.port.out.comentario.ComentarioRepositoryPort;
import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.domain.Rol;
import com.cale.demo.domain.Usuario;
import com.cale.demo.exepciones.NoAutorizadoException;

public class EliminarComentarioService implements EliminarComentarioUseCase {

    final ComentarioRepositoryPort comentarioRepositoryPort;
    final UsuarioRepositoryPort usuarioRepositoryPort;

    public EliminarComentarioService(ComentarioRepositoryPort comentarioRepositoryPort,
                                     UsuarioRepositoryPort usuarioRepositoryPort) {
        this.comentarioRepositoryPort = comentarioRepositoryPort;
        this.usuarioRepositoryPort = usuarioRepositoryPort;
    }

    @Override
    public void eliminarComentario(long id, String email) {
        Usuario usuarioActual = this.usuarioRepositoryPort.obtenerUsuarioPorMail(email);
        Usuario usuarioDelComentario = this.comentarioRepositoryPort.obtenerUsuario(id);

        if (usuarioActual.getId() != usuarioDelComentario.getId() &&
            usuarioActual.getRol() != Rol.ADMIN) {
            throw new NoAutorizadoException("No Autorizado para eliminar comentario");
        }

        this.comentarioRepositoryPort.eliminarComentario(id);
    }
}
