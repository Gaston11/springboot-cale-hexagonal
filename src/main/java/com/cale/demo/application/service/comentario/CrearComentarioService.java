package com.cale.demo.application.service.comentario;

import com.cale.demo.application.port.in.comentario.CrearComentarioUseCase;
import com.cale.demo.application.port.out.comentario.ComentarioRepositoryPort;
import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.domain.Usuario;
import com.cale.demo.infrastructure.adapter.in.web.dto.request.ComentarioRequestDto;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.ComentarioResponseDto;

public class CrearComentarioService implements CrearComentarioUseCase {

    final ComentarioRepositoryPort comentarioRepositoryPort;
    final UsuarioRepositoryPort usuarioRepositoryPort;

    public CrearComentarioService(ComentarioRepositoryPort comentarioRepositoryPort,
                                  UsuarioRepositoryPort usuarioRepositoryPort) {
        this.comentarioRepositoryPort = comentarioRepositoryPort;
        this.usuarioRepositoryPort = usuarioRepositoryPort;
    }

    @Override
    public ComentarioResponseDto crearComentario(Long id, ComentarioRequestDto comentarioRequestDto, String email) {
        Usuario usuario = this.usuarioRepositoryPort.obtenerUsuario(email);

        return this.comentarioRepositoryPort.guardarComentario(id,comentarioRequestDto,usuario);
    }
}
