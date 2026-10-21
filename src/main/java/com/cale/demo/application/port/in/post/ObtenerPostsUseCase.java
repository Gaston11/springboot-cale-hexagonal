package com.cale.demo.application.port.in.post;

import com.cale.demo.infrastructure.adapter.in.web.dto.response.PageResponse;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.PostResponseDto;
import org.springframework.data.domain.Pageable;

public interface ObtenerPostsUseCase {

    PageResponse<PostResponseDto> obtenerPosts(Pageable pageable, String titulo, Long usuarioId);

    PostResponseDto obtenerPostPorID(Long id);
}
