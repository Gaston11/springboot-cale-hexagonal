package com.cale.demo.application.service.post;

import com.cale.demo.application.port.in.post.CrearPostCommand;
import com.cale.demo.application.port.in.post.CrearPostUseCase;
import com.cale.demo.application.port.out.categoria.CategoriaRepositoryPort;
import com.cale.demo.application.port.out.post.PostRepositoryPort;
import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.domain.Categoria;
import com.cale.demo.domain.Post;
import com.cale.demo.domain.Usuario;
import com.cale.demo.application.excepciones.NoAutorizadoException;
import com.cale.demo.application.excepciones.OperacionInvalidaException;
import com.cale.demo.application.excepciones.RecursoNoEncontradoException;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

@Service
public class CrearPostService implements CrearPostUseCase {

    private final PostRepositoryPort postRepositoryPort;
    private final UsuarioRepositoryPort usuarioRepositoryPort;
    private final CategoriaRepositoryPort categoriaRepositoryPort;

    public CrearPostService(PostRepositoryPort postRepositoryPort,
                            UsuarioRepositoryPort usuarioRepositoryPort,
                            CategoriaRepositoryPort categoriaRepositoryPort) {
        this.postRepositoryPort = postRepositoryPort;
        this.usuarioRepositoryPort = usuarioRepositoryPort;
        this.categoriaRepositoryPort = categoriaRepositoryPort;
    }

    @Override
    public Post createPost(CrearPostCommand command, String email) {

        String titulo = command.getTitulo();
        String descripcion = command.getDescripcion();

        Usuario usuario = usuarioRepositoryPort.obtenerUsuarioPorMail(email)
                .orElseThrow(() ->
                        new NoAutorizadoException("Usuario no autorizado")
                );

        if (command.getCategoriaIds() == null ||
                command.getCategoriaIds().isEmpty()) {
            throw new OperacionInvalidaException(
                    "El post debe tener al menos una categoría"
            );
        }

        Set<Long> categoriasId = command.getCategoriaIds();

        Set<Categoria> categorias = new HashSet<>();

        categoriasId.forEach(categoriaId -> {
            categorias.add(
                    categoriaRepositoryPort.buscarPorId(categoriaId)
                            .orElseThrow(() ->
                                    new RecursoNoEncontradoException(
                                            "Categoria no encontrada"
                                    )
                            )
            );
        });

        Post post = new Post(titulo, descripcion, usuario, categorias);

        return postRepositoryPort.createPost(post);
    }

}
