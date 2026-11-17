package com.cale.demo.application.port.in.auth;

import com.cale.demo.domain.Usuario;

public interface RegistrarUsuarioUseCase {
    Usuario register(RegistrarUsuarioCommand registrarUsuarioCommand);
}
