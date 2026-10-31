package com.cale.demo.application.port.in.post;

import com.cale.demo.domain.Post;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.PageResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ObtenerPostsUseCase {

    Page<Post> obtenerPosts(Pageable pageable, String titulo, Long usuarioId);

    Post obtenerPostPorID(Long id);
}
