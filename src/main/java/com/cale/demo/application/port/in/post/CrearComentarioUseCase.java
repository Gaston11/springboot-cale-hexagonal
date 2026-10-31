package com.cale.demo.application.port.in.post;

import com.cale.demo.domain.Comentario;
import com.cale.demo.infrastructure.adapter.in.web.dto.request.ComentarioRequestDto;

public interface CrearComentarioUseCase {
    Comentario crearComentario(Long id, ComentarioRequestDto comentarioRequestDto, String email);
}
