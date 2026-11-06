package com.cale.demo.application.port.in.auth;

import com.cale.demo.infrastructure.adapter.in.web.dto.request.LoginRequest;
import jakarta.validation.Valid;

public interface LoginUseCase {
    String login(@Valid LoginRequest loginRequest);
}
