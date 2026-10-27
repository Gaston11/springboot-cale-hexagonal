package com.cale.demo.application.service.comentario;

import com.cale.demo.application.port.in.comentario.ObtenerComentariosUseCase;
import com.cale.demo.application.port.out.comentario.ComentarioRepositoryPort;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.ComentarioResponseDto;

import java.util.List;

public class ObtenerComentariosService implements ObtenerComentariosUseCase {

    final private ComentarioRepositoryPort comentarioRepositoryPort;

    public ObtenerComentariosService (ComentarioRepositoryPort comentarioRepositoryPort) {
        this.comentarioRepositoryPort = comentarioRepositoryPort;
    }

    @Override
    public List<ComentarioResponseDto> obtenerComentarios(Long id) {
        return this.comentarioRepositoryPort.obtenerComentarios(id);
    }
}
