package com.cale.demo.application.port.in.usuario;

import com.cale.demo.domain.Usuario;

public interface ObtenerUsuarioUseCase {
    Usuario obtenerPorId(Long id);
}
