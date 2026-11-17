package com.cale.demo.application.port.in.usuario;

import com.cale.demo.domain.Usuario;

public interface ActualizarPrioridadUseCase {
    Usuario actualizarPrioridad(Long id, Integer prioridad, String email);
}
