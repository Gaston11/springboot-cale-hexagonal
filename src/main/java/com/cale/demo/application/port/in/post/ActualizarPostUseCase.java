package com.cale.demo.application.port.in.post;

import com.cale.demo.domain.Post;

public interface ActualizarPostUseCase {

    Post actualizarPost( ActualizarPostCommand actualizarPostCommand, Long id, String email);
}
