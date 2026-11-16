package com.cale.demo.application.port.out.post;

import com.cale.demo.application.pagination.PageQuery;
import com.cale.demo.application.pagination.PageResult;
import com.cale.demo.domain.Comentario;
import com.cale.demo.domain.Post;
import com.cale.demo.domain.Usuario;

import java.util.List;

public interface PostRepositoryPort {

    Post createPost(Post post);

    PageResult<Post> findByTituloContainingIgnoreCase(
            PageQuery pageQuery,
            String titulo
    );

    PageResult<Post> findByUsuarioId(
            PageQuery pageQuery,
            Long usuarioId
    );

    PageResult<Post> findAll(PageQuery pageQuery);

    Post findPostById(Long id);

    void eliminarPost(Long id);

    Post actualizarPost(Post post);

    List<Comentario> obtenerComentarios(Long id);

    Comentario crearComentario(Long id, String comentario, Usuario  usuario);
}
