package com.cale.demo.infrastructure.adapter.out;

import com.cale.demo.application.port.out.comentario.ComentarioRepositoryPort;
import com.cale.demo.domain.Comentario;
import com.cale.demo.domain.Usuario;
import com.cale.demo.exepciones.RecursoNoEncontradoException;
import com.cale.demo.infrastructure.persistence.entity.comentario.SpringDataComentarioRepository;
import com.cale.demo.infrastructure.persistence.entity.post.SpringDataPostRepository;
import com.cale.demo.infrastructure.persistence.entity.usuario.SpringDataUsuarioRepository;

import java.util.*;

public class ComentarioRepositoryAdapter implements ComentarioRepositoryPort {

    final SpringDataComentarioRepository comentarioRepositoryPort;
    final SpringDataPostRepository postRepositoryPort;
    final SpringDataUsuarioRepository usuarioRepositoryPort;

    public ComentarioRepositoryAdapter(SpringDataComentarioRepository  comentarioRepositoryPort,
                                       SpringDataPostRepository postRepositoryPort,
                                       SpringDataUsuarioRepository usuarioRepositoryPort) {
        this.comentarioRepositoryPort = comentarioRepositoryPort;
        this.postRepositoryPort = postRepositoryPort;
        this.usuarioRepositoryPort = usuarioRepositoryPort;
    }


    @Override
    public void eliminarComentario(long id) {
        if (!this.comentarioRepositoryPort.existsById(id)) {
            throw new RecursoNoEncontradoException("No existe comentario con el id: " + id);
        }
        this.comentarioRepositoryPort.deleteById(id);
    }

    @Override
    public Comentario editarComentario(Comentario comentario, Long id) {
        return null;
    }

    @Override
    public Usuario obtenerUsuario(long id) {
        return null;
    }

}
