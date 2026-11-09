package com.cale.demo.application.port.out.usuario;

import com.cale.demo.domain.Usuario;
import com.cale.demo.infrastructure.adapter.in.web.dto.request.RegisterRequest;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.PageResponse;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepositoryPort {
    Optional<Usuario> obtenerUsuarioPorMail(String mail);

    Usuario obtenerUsuarioPorId(Long id);

    PageResponse<Usuario> obtenerUsuarios(Pageable pageable);

    List<Usuario> obtenerUsuariosPorPrioridad(Integer prioridad);

    void eliminarUsuario(Long id);

    Usuario actualizarPrioridad(Long id, Integer prioridad);

    Usuario guardar(RegisterRequest registerRequest);
}
