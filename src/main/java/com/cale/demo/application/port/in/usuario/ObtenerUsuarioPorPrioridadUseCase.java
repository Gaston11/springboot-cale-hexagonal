package com.cale.demo.application.port.in.usuario;

import com.cale.demo.domain.Usuario;

import java.util.List;

public interface ObtenerUsuarioPorPrioridadUseCase {
    List<Usuario> obtenerUsuariosPorPrioridad(Integer prioridad);
}
