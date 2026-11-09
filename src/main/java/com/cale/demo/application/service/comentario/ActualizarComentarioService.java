package com.cale.demo.application.service.comentario;

import com.cale.demo.application.port.in.comentario.ActualizarComentarioUseCase;
import com.cale.demo.application.port.out.comentario.ComentarioRepositoryPort;
import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.domain.Comentario;
import com.cale.demo.domain.Rol;
import com.cale.demo.domain.Usuario;
import com.cale.demo.excepciones.NoAutorizadoException;
import com.cale.demo.infrastructure.adapter.in.web.dto.request.ComentarioRequestDto;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class ActualizarComentarioService implements ActualizarComentarioUseCase {

    final ComentarioRepositoryPort comentarioRepositoryPort;
    final UsuarioRepositoryPort usuarioRepositoryPort;

    public ActualizarComentarioService(ComentarioRepositoryPort comentarioRepositoryPort, UsuarioRepositoryPort usuarioRepositoryPort) {
        this.comentarioRepositoryPort = comentarioRepositoryPort;
        this.usuarioRepositoryPort = usuarioRepositoryPort;
    }

    @Override
    public Comentario editarComentario(long id, ComentarioRequestDto comentarioRequestDto, String email) {
        Optional<Usuario> usuarioActual = usuarioRepositoryPort.obtenerUsuarioPorMail(email);
        Usuario usuarioDeComentario = comentarioRepositoryPort.obtenerUsuario(id);

        if (!usuarioActual.get().getId().equals(usuarioDeComentario.getId()) &&
            usuarioActual.get().getRol() != Rol.ADMIN) {
            throw new NoAutorizadoException("No autorizado a editar comentario");
        }

        return this.comentarioRepositoryPort.editarComentario(comentarioRequestDto,id);
    }
}
