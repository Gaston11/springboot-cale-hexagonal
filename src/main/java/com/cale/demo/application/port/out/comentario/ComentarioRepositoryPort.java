package com.cale.demo.application.port.out.comentario;

import com.cale.demo.domain.Comentario;
import com.cale.demo.domain.Usuario;
import com.cale.demo.infrastructure.adapter.in.web.dto.request.ComentarioRequestDto;

public interface ComentarioRepositoryPort {

    void eliminarComentario(long id);

    Comentario editarComentario(ComentarioRequestDto comentarioRequestDto, Long id);

    Usuario obtenerUsuario(long id);

}
