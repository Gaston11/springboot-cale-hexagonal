package com.cale.demo.application.port.in.auth;

import com.cale.demo.domain.Usuario;
import com.cale.demo.infrastructure.adapter.in.web.dto.request.RegisterRequest;
import jakarta.validation.Valid;

public interface RegistrarUsuarioUseCase {
    Usuario register(@Valid RegisterRequest registerRequest);
}
