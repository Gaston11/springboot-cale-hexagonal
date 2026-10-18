package com.cale.demo.application.port.in.post;

import com.cale.demo.infrastructure.adapter.in.web.dto.request.PostRequestDto;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.PostResponseDto;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface CrearPostUseCase {
    PostResponseDto createPost(PostRequestDto postRequestDto, String email);
}
