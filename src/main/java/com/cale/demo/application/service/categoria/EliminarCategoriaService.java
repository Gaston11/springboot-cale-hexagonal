package com.cale.demo.application.service.categoria;

import com.cale.demo.application.port.in.categoria.EliminarCategoriaUseCase;
import com.cale.demo.application.port.out.categoria.CategoriaRepositoryPort;
import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.domain.Categoria;
import com.cale.demo.domain.Rol;
import com.cale.demo.domain.Usuario;
import com.cale.demo.application.excepciones.NoAutorizadoException;
import com.cale.demo.application.excepciones.RecursoNoEncontradoException;
import org.springframework.stereotype.Service;

@Service
public class EliminarCategoriaService implements EliminarCategoriaUseCase {

    private final CategoriaRepositoryPort categoriaRepositoryPort;
    private final UsuarioRepositoryPort usuarioRepositoryPort;

    public EliminarCategoriaService(
            CategoriaRepositoryPort categoriaRepositoryPort,
            UsuarioRepositoryPort usuarioRepositoryPort) {

        this.categoriaRepositoryPort = categoriaRepositoryPort;
        this.usuarioRepositoryPort = usuarioRepositoryPort;
    }

    @Override
    public void eliminarCategoria(Long id, String email) {

        Usuario usuario = usuarioRepositoryPort.obtenerUsuarioPorMail(email)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException("Usuario no encontrado"));

        if (usuario.getRol() != Rol.ADMIN) {
            throw new NoAutorizadoException("No puedes eliminar categoria");
        }

        Categoria categoria = categoriaRepositoryPort.buscarPorId(id)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException("Categoria no encontrada"));

        categoriaRepositoryPort.eliminar(categoria);
    }
}