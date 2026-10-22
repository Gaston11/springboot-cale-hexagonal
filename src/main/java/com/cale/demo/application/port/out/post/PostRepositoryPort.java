package com.cale.demo.application.port.out.post;

import com.cale.demo.domain.Post;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.PostResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PostRepositoryPort {

    Post createPost(Post post);

    Page<Post> findByTituloContainingIgnoreCase(Pageable pageable, String titulo);

    Page<Post> findByUsuarioId(Pageable pageable, Long usuarioId);

    Page<Post> findAll(Pageable pageable);

    Post findPostById(Long id);

    void eliminarPost(Long id);
}
