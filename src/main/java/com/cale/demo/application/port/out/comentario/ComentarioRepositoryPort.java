package com.cale.demo.application.port.out.comentario;

import com.cale.demo.domain.Usuario;
import com.cale.demo.infrastructure.adapter.in.web.dto.request.ComentarioRequestDto;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.ComentarioResponseDto;

import java.util.List;

public interface ComentarioRepositoryPort {
    ComentarioResponseDto guardarComentario(Long id, ComentarioRequestDto comentarioRequestDto, Usuario usuario);

    List<ComentarioResponseDto> obtenerComentarios(Long id);
}
