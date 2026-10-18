package com.cale.demo.application.service.post;

import com.cale.demo.application.port.in.post.CrearPostUseCase;
import com.cale.demo.application.port.in.post.ObtenerPostsUseCase;
import com.cale.demo.application.port.out.categoria.CategoriaRepositoryPort;
import com.cale.demo.application.port.out.post.PostRepositoryPort;
import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.domain.Categoria;
import com.cale.demo.domain.Post;
import com.cale.demo.domain.Usuario;
import com.cale.demo.exepciones.RecursoNoEncontradoException;
import com.cale.demo.infrastructure.adapter.in.web.dto.request.PostRequestDto;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.PostResponseDto;

import java.util.HashSet;
import java.util.Set;

public class CrearPostService extends ToolsPost implements CrearPostUseCase {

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
    public PostResponseDto createPost(PostRequestDto postRequestDto, String email) {
        String titulo = postRequestDto.getTitulo();
        String descripcion = postRequestDto.getDescripcion();
        Usuario usuario = this.usuarioRepositoryPort.obtenerUsuario(email);
        Set<Long> categoriasId = postRequestDto.getCategoriaIds();
        Set<Categoria> categorias = new HashSet<Categoria>();
        categoriasId.forEach(categoriaId -> {
            categorias.add(categoriaRepositoryPort.buscarPorId(categoriaId)
                    .orElseThrow( ()-> new RecursoNoEncontradoException("Categoria no encontrada")));
        });

        Post post = new Post(titulo, descripcion, usuario, categorias);
        return convertirPostADto(this.postRepositoryPort.createPost(post));
    }

}
