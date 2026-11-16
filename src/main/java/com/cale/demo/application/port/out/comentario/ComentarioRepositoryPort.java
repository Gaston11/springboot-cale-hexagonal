package com.cale.demo.application.port.out.comentario;

import com.cale.demo.domain.Comentario;
import com.cale.demo.domain.Usuario;

public interface ComentarioRepositoryPort {

    void eliminarComentario(long id);

    Comentario editarComentario(String comentario, Long id);

    Usuario obtenerUsuario(long id);

    Comentario crearComentario(Long postId, String comentario, Usuario usuario);

}
