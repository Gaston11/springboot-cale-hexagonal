package com.cale.demo.application.port.out.usuario;

import com.cale.demo.domain.Usuario;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.PageResponse;
import org.springframework.data.domain.Pageable;

public interface UsuarioRepositoryPort {
    Usuario obtenerUsuarioPorMail(String mail);

    Usuario obtenerUsuarioPorId(Long id);

    PageResponse<Usuario> obtenerUsuarios(Pageable pageable);
}
