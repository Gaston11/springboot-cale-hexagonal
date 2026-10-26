package com.cale.demo.application.port.in.post;

import com.cale.demo.infrastructure.adapter.in.web.dto.request.PostRequestDto;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.PostResponseDto;
import jakarta.validation.Valid;

public interface ActualizarPostUseCase {

    PostResponseDto actualizarPost(@Valid PostRequestDto postRequestDto, Long id, String email);
}
