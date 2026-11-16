package com.cale.demo.application.port.in.post;

import com.cale.demo.application.pagination.PageQuery;
import com.cale.demo.application.pagination.PageResult;
import com.cale.demo.domain.Post;

public interface ObtenerPostsUseCase {

    PageResult<Post> obtenerPosts(PageQuery pageQuery, String titulo, Long usuarioId);

    Post obtenerPostPorID(Long id);
}
