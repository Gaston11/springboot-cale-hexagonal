package com.cale.demo.application.service.post;

import com.cale.demo.application.pagination.PageQuery;
import com.cale.demo.application.pagination.PageResult;
import com.cale.demo.application.port.in.post.ObtenerPostsUseCase;
import com.cale.demo.application.port.out.post.PostRepositoryPort;
import com.cale.demo.domain.Post;
import org.springframework.stereotype.Service;

@Service
public class ObtenerPostsService implements ObtenerPostsUseCase {

    private final PostRepositoryPort postRepositoryPort;

    public ObtenerPostsService(PostRepositoryPort postRepositoryPort) {
        this.postRepositoryPort = postRepositoryPort;
    }

    @Override
    public PageResult<Post> obtenerPosts(
            PageQuery pageQuery,
            String titulo,
            Long usuarioId) {

        if (titulo != null && !titulo.isBlank()) {
            return postRepositoryPort.findByTituloContainingIgnoreCase(
                    pageQuery, titulo);
        }

        if (usuarioId != null) {
            return postRepositoryPort.findByUsuarioId(
                    pageQuery, usuarioId);
        }

        return postRepositoryPort.findAll(pageQuery);
    }

    @Override
    public Post obtenerPostPorID(Long id) {
        return postRepositoryPort.findPostById(id);
    }
}