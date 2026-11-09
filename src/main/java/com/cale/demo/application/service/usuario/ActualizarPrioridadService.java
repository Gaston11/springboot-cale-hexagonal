package com.cale.demo.application.service.usuario;

import com.cale.demo.application.port.in.usuario.ActualizarPrioridadUseCase;
import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.domain.Rol;
import com.cale.demo.domain.Usuario;
import com.cale.demo.excepciones.NoAutorizadoException;
import com.cale.demo.infrastructure.adapter.in.web.dto.request.PrioridadRequest;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.UsuarioResponseDto;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class ActualizarPrioridadService implements ActualizarPrioridadUseCase {

    final UsuarioRepositoryPort usuarioRepositoryPort;

    public ActualizarPrioridadService(UsuarioRepositoryPort usuarioRepositoryPort) {
        this.usuarioRepositoryPort = usuarioRepositoryPort;
    }

    @Override
    public UsuarioResponseDto actualizarPrioridad(Long id, PrioridadRequest prioridad, String email) {
        Optional<Usuario> usuario = this.usuarioRepositoryPort.obtenerUsuarioPorMail(email);

        if (usuario.get().getRol() != Rol.ADMIN){
            throw new NoAutorizadoException("No autorizado");
        }

        Usuario usuarioActualizado = this.usuarioRepositoryPort.actualizarPrioridad(id,prioridad.getPrioridad());

        UsuarioResponseDto usuarioResponseDto = new UsuarioResponseDto();
        usuarioResponseDto.setId(usuarioActualizado.getId());
        usuarioResponseDto.setNombre(usuarioActualizado.getNombre());
        return usuarioResponseDto;
    }
}
