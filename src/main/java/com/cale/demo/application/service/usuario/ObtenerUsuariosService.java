package com.cale.demo.application.service.usuario;

import com.cale.demo.application.port.in.usuario.ObtenerUsuariosUseCase;
import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.domain.Usuario;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.PageResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class ObtenerUsuariosService implements ObtenerUsuariosUseCase {

    final UsuarioRepositoryPort usuarioRepositoryPort;

    public ObtenerUsuariosService(UsuarioRepositoryPort usuarioRepositoryPort) {
        this.usuarioRepositoryPort = usuarioRepositoryPort;
    }

    @Override
    public PageResponse<Usuario> obtenerUsuarios(Pageable pageable) {
        return this.usuarioRepositoryPort.obtenerUsuarios(pageable);
    }
}
