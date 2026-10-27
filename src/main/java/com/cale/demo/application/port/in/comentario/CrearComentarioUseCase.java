package com.cale.demo.application.port.in.comentario;

import com.cale.demo.infrastructure.adapter.in.web.dto.request.ComentarioRequestDto;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.ComentarioResponseDto;
import jakarta.validation.Valid;

public interface CrearComentarioUseCase {
    ComentarioResponseDto crearComentario(Long id, @Valid ComentarioRequestDto comentarioRequestDto, String email);
}
