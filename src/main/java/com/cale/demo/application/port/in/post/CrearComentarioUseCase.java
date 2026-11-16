package com.cale.demo.application.port.in.post;

import com.cale.demo.domain.Comentario;

public interface CrearComentarioUseCase {
    Comentario crearComentario(Long id, String comentario, String email);
}
