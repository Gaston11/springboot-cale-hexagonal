package com.cale.demo.application.port.out.comentario;

import com.cale.demo.domain.Comentario;
import com.cale.demo.domain.Usuario;

public interface ComentarioRepositoryPort {

    void eliminarComentario(long id);

    Comentario editarComentario(Comentario comentario, Long id);

    Usuario obtenerUsuario(long id);

}
