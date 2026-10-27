package com.cale.demo.application.port.in.comentario;

import com.cale.demo.infrastructure.adapter.in.web.dto.response.ComentarioResponseDto;

import java.util.List;

public interface ObtenerComentariosUseCase {
    List<ComentarioResponseDto> obtenerComentarios(Long id);
}
