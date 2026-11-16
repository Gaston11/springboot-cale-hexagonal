package com.cale.demo.application.port.in.usuario;

import com.cale.demo.application.pagination.PageQuery;
import com.cale.demo.application.pagination.PageResult;
import com.cale.demo.domain.Usuario;

public interface ObtenerUsuariosUseCase {

    PageResult<Usuario> obtenerUsuarios(PageQuery pageQuery);
}
