package com.cale.demo.application.port.in.post;

import com.cale.demo.domain.Post;

public interface CrearPostUseCase {
    Post createPost(CrearPostCommand crearPostCommand, String email);
}
