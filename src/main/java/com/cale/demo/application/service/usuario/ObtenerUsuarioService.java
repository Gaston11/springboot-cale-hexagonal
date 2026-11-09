package com.cale.demo.application.service.usuario;

import com.cale.demo.application.port.in.usuario.ObtenerUsuarioUseCase;
import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.domain.Usuario;
import org.springframework.stereotype.Service;

@Service
public class ObtenerUsuarioService implements ObtenerUsuarioUseCase {

    final UsuarioRepositoryPort usuarioRepositoryPort;

    public ObtenerUsuarioService(UsuarioRepositoryPort usuarioRepositoryPort){
        this.usuarioRepositoryPort = usuarioRepositoryPort;
    }

    @Override
    public Usuario obtenerPorId(Long id) {
        return this.usuarioRepositoryPort.obtenerUsuarioPorId(id);
    }
}
