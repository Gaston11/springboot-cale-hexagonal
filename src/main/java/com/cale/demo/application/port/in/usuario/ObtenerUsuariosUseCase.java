package com.cale.demo.application.port.in.usuario;

import com.cale.demo.domain.Usuario;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.PageResponse;
import org.springframework.data.domain.Pageable;

public interface ObtenerUsuariosUseCase {

    PageResponse<Usuario> obtenerUsuarios(Pageable pageable);
}
