
package com.cale.demo.application.service.post;

import com.cale.demo.application.port.in.post.ActualizarPostCommand;
import com.cale.demo.application.port.in.post.ActualizarPostUseCase;
import com.cale.demo.application.port.out.categoria.CategoriaRepositoryPort;
import com.cale.demo.application.port.out.post.PostRepositoryPort;
import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.domain.Categoria;
import com.cale.demo.domain.Post;
import com.cale.demo.domain.Rol;
import com.cale.demo.domain.Usuario;
import com.cale.demo.application.excepciones.NoAutorizadoException;
import com.cale.demo.application.excepciones.OperacionInvalidaException;
import com.cale.demo.application.excepciones.RecursoNoEncontradoException;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

@Service
public class ActualizarPostService implements ActualizarPostUseCase {

    private final PostRepositoryPort postRepositoryPort;
    private final UsuarioRepositoryPort usuarioRepositoryPort;
    private final CategoriaRepositoryPort categoriaRepositoryPort;

    public ActualizarPostService(
            PostRepositoryPort postRepositoryPort,
            UsuarioRepositoryPort usuarioRepositoryPort,
            CategoriaRepositoryPort categoriaRepositoryPort) {

        this.postRepositoryPort = postRepositoryPort;
        this.usuarioRepositoryPort = usuarioRepositoryPort;
        this.categoriaRepositoryPort = categoriaRepositoryPort;
    }

    @Override
    public Post actualizarPost(
            ActualizarPostCommand command,
            Long id,
            String email) {

        Post post = postRepositoryPort.findPostById(id);

        Usuario usuarioActual = usuarioRepositoryPort
                .obtenerUsuarioPorMail(email)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException("Usuario no encontrado")
                );

        boolean esPropietario =
                post.getUsuario().getId().equals(usuarioActual.getId());

        boolean esAdmin = usuarioActual.getRol() == Rol.ADMIN;

        if (!esPropietario && !esAdmin) {
            throw new NoAutorizadoException(
                    "No puedes editar el post con id: " + id
            );
        }

        if (command.getCategoriaIds() == null ||
                command.getCategoriaIds().isEmpty()) {
            throw new OperacionInvalidaException(
                    "El post debe tener al menos una categoría"
            );
        }

        Set<Categoria> categorias = new HashSet<>();

        for (Long categoriaId : command.getCategoriaIds()) {

            Categoria categoria = categoriaRepositoryPort
                    .buscarPorId(categoriaId)
                    .orElseThrow(() ->
                            new RecursoNoEncontradoException(
                                    "Categoria no encontrada"
                            )
                    );

            categorias.add(categoria);
        }

        post.actualizar(
                command.getTitulo(),
                command.getDescripcion(),
                categorias
        );

        return postRepositoryPort.actualizarPost(post);
    }
}
