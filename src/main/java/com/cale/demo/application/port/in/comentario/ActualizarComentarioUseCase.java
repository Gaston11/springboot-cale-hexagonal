package com.cale.demo.application.port.in.comentario;

import com.cale.demo.domain.Comentario;
import com.cale.demo.infrastructure.adapter.in.web.dto.request.ComentarioRequestDto;

public interface ActualizarComentarioUseCase {
    Comentario editarComentario(long id, ComentarioRequestDto comentarioRequestDto, String email);
}
