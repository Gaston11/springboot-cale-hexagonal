package com.cale.demo.application.port.in.comentario;

import com.cale.demo.domain.Comentario;

public interface ActualizarComentarioUseCase {
    Comentario editarComentario(long id, String comentario, String email);
}
