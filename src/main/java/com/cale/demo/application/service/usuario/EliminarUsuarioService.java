package com.cale.demo.application.service.usuario;

import com.cale.demo.application.port.in.usuario.EliminarUsuarioUseCase;
import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.domain.Rol;
import com.cale.demo.domain.Usuario;
import com.cale.demo.exepciones.NoAutorizadoException;
import com.cale.demo.infrastructure.persistence.entity.usuario.UsuarioJPAEntity;

public class EliminarUsuarioService implements EliminarUsuarioUseCase {

    private UsuarioRepositoryPort usuarioRepositoryPort;

    public EliminarUsuarioService(UsuarioRepositoryPort usuarioRepositoryPort) {
        this.usuarioRepositoryPort = usuarioRepositoryPort;
    }

    @Override
    public void eliminarUsuario(Long id, String email) {
        Usuario usuario = this.usuarioRepositoryPort.obtenerUsuarioPorMail(email);
        if (usuario.getRol() != Rol.ADMIN){
            throw new NoAutorizadoException("No se puede eliminar usuario.");
        }

        this.usuarioRepositoryPort.eliminarUsuario(id);
    }
}
