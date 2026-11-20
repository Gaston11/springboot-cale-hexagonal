package com.cale.demo.application.service.comentario;

import com.cale.demo.application.port.in.comentario.EliminarComentarioUseCase;
import com.cale.demo.application.port.out.comentario.ComentarioRepositoryPort;
import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.domain.Rol;
import com.cale.demo.domain.Usuario;
import com.cale.demo.excepciones.NoAutorizadoException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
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
        Usuario usuarioActual = this.usuarioRepositoryPort.obtenerUsuarioPorMail(email)
                .orElseThrow(() -> new NoAutorizadoException(
                        "Usuario no encontrado"
                ));
        Usuario usuarioDelComentario = this.comentarioRepositoryPort.obtenerUsuario(id);

        boolean esPropietario = usuarioActual.getId().equals(usuarioDelComentario.getId());
        boolean esAdmin = usuarioActual.getRol() == Rol.ADMIN;

        if (!esPropietario && !esAdmin) {
            throw new NoAutorizadoException(
                    "No autorizado a editar comentario"
            );
        }

        this.comentarioRepositoryPort.eliminarComentario(id);
    }
}
