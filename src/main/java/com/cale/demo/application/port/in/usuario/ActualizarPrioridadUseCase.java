package com.cale.demo.application.port.in.usuario;

import com.cale.demo.infrastructure.adapter.in.web.dto.request.PrioridadRequest;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.UsuarioResponseDto;

public interface ActualizarPrioridadUseCase {
    UsuarioResponseDto actualizarPrioridad(Long id, PrioridadRequest prioridad, String email);
}
