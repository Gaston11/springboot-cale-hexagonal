package com.cale.demo.application.port.out.comentario;

import com.cale.demo.domain.Comentario;
import com.cale.demo.domain.Usuario;

import java.util.List;

public interface ComentarioRepositoryPort {

    void eliminarComentario(long id);

    Comentario editarComentario(String comentario, Long id);

    Usuario obtenerAutorDelComentario(long comentarioId);

    Comentario crearComentario(Long postId, String comentario, Usuario usuario);

    List<Comentario> obtenerComentariosPorPostId(Long postId);

}
