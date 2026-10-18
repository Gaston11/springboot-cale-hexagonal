package com.cale.demo.services;

import com.cale.demo.domain.Usuario;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.PageResponse;
import com.cale.demo.infrastructure.adapter.in.web.dto.request.PrioridadRequest;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.UsuarioResponseDto;
import com.cale.demo.exepciones.NoAutorizadoException;
import com.cale.demo.exepciones.RecursoNoEncontradoException;
import com.cale.demo.domain.Rol;
import com.cale.demo.repositories.UsuarioRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class UsuarioService {
    /*
    private final UsuarioRepository usuarioRepository;
    private final CurrentUserService currentUserService;

    public UsuarioService(CurrentUserService currentUserService, UsuarioRepository usuarioRepository) {
        this.currentUserService = currentUserService;
        this.usuarioRepository = usuarioRepository;
    }


    public PageResponse<UsuarioResponseDto> obtenerUsuarios(Pageable pageable) {
        Page<Usuario> pagina = usuarioRepository.findAll(pageable);

        return new PageResponse<>(
                pagina.getContent().stream().map(this::convertirAUsuarioDto).toList(),
                pagina.getNumber(),
                pagina.getSize(),
                pagina.getTotalElements(),
                pagina.getTotalPages()
        );
    }

    private UsuarioResponseDto convertirAUsuarioDto(Usuario usuario) {
        UsuarioResponseDto usuarioResponseDto = new UsuarioResponseDto();
        usuarioResponseDto.setId(usuario.getId());
        usuarioResponseDto.setNombre(usuario.getNombre());
        usuarioResponseDto.setFechaCreacion(usuario.getFechaCreacion());
        usuarioResponseDto.setFechaActualizacion(usuario.getFechaModificacion());

        return usuarioResponseDto;
    }

    public UsuarioResponseDto obtenerPorId(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado con ID: " + id));
        return convertirAUsuarioDto(usuario);
    }

    public List<UsuarioResponseDto> obtenerUsuariosPorPrioridad(Integer prioridad) {
        List<Usuario> usuarios = usuarioRepository.findByPrioridad(prioridad);

        if (usuarios.isEmpty()) {
            throw new RecursoNoEncontradoException("No se encontraron usuarios con esa prioridad");
        }

        return usuarios.stream()
                .map(this::convertirAUsuarioDto)
                .toList();
    }

    public void eliminarUsuario(Long id) {
        Usuario usuarioActual = this.currentUserService.getCurrentUser();

        if (usuarioActual.getRol() != Rol.ADMIN) {
            throw new NoAutorizadoException("No puedes eliminar este usuario");
        }

        if (!usuarioRepository.existsById(id)) {
            throw new RecursoNoEncontradoException("Usuario no encontrado con ID: " + id);
        }

        usuarioRepository.deleteById(id);

    }

    public UsuarioResponseDto actualizarPrioridad(long id, PrioridadRequest prioridad) {
        Usuario usuarioActual = this.currentUserService.getCurrentUser();

        if (usuarioActual.getRol() != Rol.ADMIN ) {
            throw new NoAutorizadoException("No puedes editar este usuario");
        }

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado con ID: " + id));
        usuario.setPrioridad(prioridad.getPrioridad());
        return this.convertirAUsuarioDto(usuarioRepository.save(usuario));

    }

     */
}
