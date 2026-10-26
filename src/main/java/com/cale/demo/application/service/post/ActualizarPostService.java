package com.cale.demo.application.service.post;

import com.cale.demo.application.port.in.post.ActualizarPostUseCase;
import com.cale.demo.application.port.out.categoria.CategoriaRepositoryPort;
import com.cale.demo.application.port.out.post.PostRepositoryPort;
import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.domain.Categoria;
import com.cale.demo.domain.Post;
import com.cale.demo.domain.Rol;
import com.cale.demo.domain.Usuario;
import com.cale.demo.exepciones.NoAutorizadoException;
import com.cale.demo.infrastructure.adapter.in.web.dto.request.PostRequestDto;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.PostResponseDto;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

public class ActualizarPostService extends ToolsPost implements ActualizarPostUseCase  {

    private PostRepositoryPort postRepositoryPort;
    private UsuarioRepositoryPort usuarioRepositoryPort;
    private CategoriaRepositoryPort categoriaRepositoryPort;

    public ActualizarPostService(PostRepositoryPort postRepositoryPort, UsuarioRepositoryPort usuarioRepositoryPort,
                                 CategoriaRepositoryPort categoriaRepositoryPort) {
        this.postRepositoryPort = postRepositoryPort;
        this.usuarioRepositoryPort = usuarioRepositoryPort;
        this.categoriaRepositoryPort = categoriaRepositoryPort;
    }

    @Override
    public PostResponseDto actualizarPost(PostRequestDto postRequestDto, Long id, String email) {
        Post post = this.postRepositoryPort.findPostById(id);
        Usuario usuarioActual = this.usuarioRepositoryPort.obtenerUsuario(email);

        if (!post.getUsuario().getId().equals(usuarioActual.getId()) &&
            (usuarioActual.getRol() != Rol.ADMIN)) {
            throw new NoAutorizadoException("No puedes editar el post con id: " + id);
        }

        post.setTitulo(postRequestDto.getTitulo());
        post.setDescripcion(postRequestDto.getDescripcion());
        Set<Long> ids = postRequestDto.getCategoriaIds();
        Set<Categoria> categorias = new HashSet<>();
        for (Long idCategoria : ids){
            Optional<Categoria> categoriaActual = categoriaRepositoryPort.buscarPorId(idCategoria);
            categorias.add(categoriaActual.get());
        }
        post.setCategorias(categorias);

        System.out.println("POST ANTES: " + post);
        System.out.println("REPOSITORY: " + postRepositoryPort.getClass().getName());
        Post postActualizado = this.postRepositoryPort.actualizarPost(post);

        System.out.println("POST DESPUÉS: " + postActualizado);

        return this.convertirPostADto(postActualizado);
    }
}
