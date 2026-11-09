package com.cale.demo.application.port.in.post;

import com.cale.demo.domain.Post;
import com.cale.demo.infrastructure.adapter.in.web.dto.request.PostRequestDto;

public interface CrearPostUseCase {
    Post createPost(CrearPostCommand crearPostCommand, String email);
}
