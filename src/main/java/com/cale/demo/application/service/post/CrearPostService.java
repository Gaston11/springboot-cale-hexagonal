package com.cale.demo.application.service.post;

import com.cale.demo.application.port.in.post.CrearPostCommand;
import com.cale.demo.application.port.in.post.CrearPostUseCase;
import com.cale.demo.application.port.out.categoria.CategoriaRepositoryPort;
import com.cale.demo.application.port.out.post.PostRepositoryPort;
import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.domain.Categoria;
import com.cale.demo.domain.Post;
import com.cale.demo.domain.Usuario;
import com.cale.demo.exepciones.RecursoNoEncontradoException;
import com.cale.demo.infrastructure.adapter.in.web.dto.request.PostRequestDto;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Optional;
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

        Optional<Usuario> usuario = usuarioRepositoryPort.obtenerUsuarioPorMail(email);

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

        Post post = new Post(titulo, descripcion, usuario.get(), categorias);

        return postRepositoryPort.createPost(post);
    }

}
