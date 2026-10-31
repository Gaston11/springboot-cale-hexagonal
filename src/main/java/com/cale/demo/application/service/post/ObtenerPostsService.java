package com.cale.demo.application.service.post;

import com.cale.demo.application.port.in.post.ObtenerPostsUseCase;
import com.cale.demo.application.port.out.post.PostRepositoryPort;
import com.cale.demo.domain.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public class ObtenerPostsService extends ToolsPost implements ObtenerPostsUseCase {

    final PostRepositoryPort postRepositoryPort;

    public ObtenerPostsService(PostRepositoryPort postRepositoryPort) {
        this.postRepositoryPort = postRepositoryPort;
    }

    @Override
    public Page<Post> obtenerPosts(Pageable pageable, String titulo, Long usuarioId) {
        Page<Post> page;

        if(titulo != null && !titulo.isBlank()){
            page = postRepositoryPort.findByTituloContainingIgnoreCase(pageable, titulo);
        } else if (usuarioId != null) {
            page = postRepositoryPort.findByUsuarioId(pageable,usuarioId);
        } else {
            page = postRepositoryPort.findAll(pageable);
        }

        return page;
    }

    @Override
    public Post obtenerPostPorID(Long id) {
        return this.postRepositoryPort.findPostById(id);
    }
}
