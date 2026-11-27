package com.cale.demo.application.service.usuario;

import com.cale.demo.application.pagination.PageQuery;
import com.cale.demo.application.pagination.PageResult;
import com.cale.demo.application.port.in.usuario.ObtenerUsuariosUseCase;
import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.domain.Usuario;
import org.springframework.stereotype.Service;

@Service
public class ObtenerUsuariosService implements ObtenerUsuariosUseCase {

    final UsuarioRepositoryPort usuarioRepositoryPort;

    public ObtenerUsuariosService(UsuarioRepositoryPort usuarioRepositoryPort) {
        this.usuarioRepositoryPort = usuarioRepositoryPort;
    }

    @Override
    public PageResult<Usuario> obtenerUsuarios(PageQuery pageQuery) {
        return this.usuarioRepositoryPort.obtenerUsuarios(pageQuery);
    }
}
