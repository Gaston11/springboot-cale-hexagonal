package com.cale.demo.application.service.comentario;

import com.cale.demo.application.port.in.post.ObtenerComentariosUseCase;
import com.cale.demo.application.port.out.comentario.ComentarioRepositoryPort;
import com.cale.demo.application.port.out.post.PostRepositoryPort;
import com.cale.demo.domain.Comentario;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ObtenerComentariosService implements ObtenerComentariosUseCase {

    final private ComentarioRepositoryPort comentarioRepositoryPort;

    public ObtenerComentariosService (ComentarioRepositoryPort comentarioRepositoryPort) {
        this.comentarioRepositoryPort = comentarioRepositoryPort;
    }

    @Override
    public List<Comentario> obtenerComentarios(Long id) {
        return this.comentarioRepositoryPort.obtenerComentariosPorPostId(id);
    }
}
