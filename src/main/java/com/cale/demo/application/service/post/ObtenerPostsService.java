package com.cale.demo.application.service.post;

import com.cale.demo.application.port.in.post.ObtenerPostsUseCase;
import com.cale.demo.application.port.out.post.PostRepositoryPort;
import com.cale.demo.domain.Post;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.PageResponse;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.PostResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public class ObtenerPostsService extends ToolsPost implements ObtenerPostsUseCase {

    final PostRepositoryPort postRepositoryPort;

    public ObtenerPostsService(PostRepositoryPort postRepositoryPort) {
        this.postRepositoryPort = postRepositoryPort;
    }

    @Override
    public PageResponse<PostResponseDto> obtenerPosts(Pageable pageable, String titulo, Long usuarioId) {
        Page<Post> page;

        if(titulo != null && !titulo.isBlank()){
            page = postRepositoryPort.findByTituloContainingIgnoreCase(pageable, titulo);
        } else if (usuarioId != null) {
            page = postRepositoryPort.findByUsuarioId(pageable,usuarioId);
        } else {
            page = postRepositoryPort.findAll(pageable);
        }

        return new PageResponse<>(
                page.getContent().stream().map(this::convertirPostADto).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }

    @Override
    public PostResponseDto obtenerPostPorID(Long id) {
        Post post = this.postRepositoryPort.findPostById(id);
        return this.convertirPostADto(post);
    }
}
