package com.cale.demo.application.service.post;

import com.cale.demo.application.port.in.post.ObtenerComentariosUseCase;
import com.cale.demo.application.port.out.post.PostRepositoryPort;
import com.cale.demo.domain.Comentario;

import java.util.List;

public class ObtenerComentariosService implements ObtenerComentariosUseCase {

    final private PostRepositoryPort postRepositoryPort;

    public ObtenerComentariosService (PostRepositoryPort postRepositoryPort) {
        this.postRepositoryPort = postRepositoryPort;
    }

    @Override
    public List<Comentario> obtenerComentarios(Long id) {
        return this.postRepositoryPort.obtenerComentarios(id);
    }
}
