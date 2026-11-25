package com.cale.demo.application.service.usuario;

import com.cale.demo.application.port.in.usuario.ActualizarPrioridadUseCase;
import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.domain.Rol;
import com.cale.demo.domain.Usuario;
import com.cale.demo.application.excepciones.NoAutorizadoException;
import org.springframework.stereotype.Service;

@Service
public class ActualizarPrioridadService implements ActualizarPrioridadUseCase {

    final UsuarioRepositoryPort usuarioRepositoryPort;

    public ActualizarPrioridadService(UsuarioRepositoryPort usuarioRepositoryPort) {
        this.usuarioRepositoryPort = usuarioRepositoryPort;
    }

    @Override
    public Usuario actualizarPrioridad(Long id, Integer prioridad, String email) {
        Usuario usuario = this.usuarioRepositoryPort
                .obtenerUsuarioPorMail(email)
                .orElseThrow(() ->
                        new NoAutorizadoException("No autorizado"));

        if (usuario.getRol() != Rol.ADMIN){
            throw new NoAutorizadoException("No autorizado");
        }

        return this.usuarioRepositoryPort.actualizarPrioridad(id, prioridad);
    }
}
