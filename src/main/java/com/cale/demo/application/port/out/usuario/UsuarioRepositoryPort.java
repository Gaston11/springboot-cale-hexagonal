package com.cale.demo.application.port.out.usuario;

import com.cale.demo.application.pagination.PageQuery;
import com.cale.demo.application.pagination.PageResult;
import com.cale.demo.domain.Usuario;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepositoryPort {
    Optional<Usuario> obtenerUsuarioPorMail(String mail);

    Usuario obtenerUsuarioPorId(Long id);

    PageResult<Usuario> obtenerUsuarios(PageQuery pageQuery);

    List<Usuario> obtenerUsuariosPorPrioridad(Integer prioridad);

    void eliminarUsuario(Long id);

    Usuario actualizarPrioridad(Long id, Integer prioridad);

    Usuario guardar(Usuario usuario);
}
