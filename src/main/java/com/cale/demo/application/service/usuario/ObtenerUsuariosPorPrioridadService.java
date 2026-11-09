package com.cale.demo.application.service.usuario;

import com.cale.demo.application.port.in.usuario.ObtenerUsuarioPorPrioridadUseCase;
import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.domain.Usuario;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ObtenerUsuariosPorPrioridadService implements ObtenerUsuarioPorPrioridadUseCase {

    final UsuarioRepositoryPort usuarioRepositoryPort;

    public ObtenerUsuariosPorPrioridadService(UsuarioRepositoryPort usuarioRepositoryPort) {
        this.usuarioRepositoryPort = usuarioRepositoryPort;
    }

    @Override
    public List<Usuario> obtenerUsuariosPorPrioridad(Integer prioridad) {
        return this.usuarioRepositoryPort.obtenerUsuariosPorPrioridad(prioridad);
    }
}
