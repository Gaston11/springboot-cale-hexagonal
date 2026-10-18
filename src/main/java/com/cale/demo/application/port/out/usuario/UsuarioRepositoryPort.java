package com.cale.demo.application.port.out.usuario;

import com.cale.demo.domain.Usuario;

public interface UsuarioRepositoryPort {
    Usuario obtenerUsuario(String email);
}
