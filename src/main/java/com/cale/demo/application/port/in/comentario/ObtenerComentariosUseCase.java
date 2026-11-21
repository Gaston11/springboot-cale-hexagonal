package com.cale.demo.application.port.in.comentario;

import com.cale.demo.domain.Comentario;

import java.util.List;

public interface ObtenerComentariosUseCase {
    List<Comentario> obtenerComentarios(Long id);
}
