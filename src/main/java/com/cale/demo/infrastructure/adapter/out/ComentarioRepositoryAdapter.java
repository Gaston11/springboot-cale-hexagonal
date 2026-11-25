package com.cale.demo.infrastructure.adapter.out;

import com.cale.demo.application.port.out.comentario.ComentarioRepositoryPort;
import com.cale.demo.domain.Categoria;
import com.cale.demo.domain.Comentario;
import com.cale.demo.domain.Post;
import com.cale.demo.domain.Usuario;
import com.cale.demo.application.excepciones.RecursoNoEncontradoException;
import com.cale.demo.infrastructure.persistence.entity.categoria.CategoriaJPAEntity;
import com.cale.demo.infrastructure.persistence.entity.comentario.ComentarioJPAEntity;
import com.cale.demo.infrastructure.persistence.entity.comentario.SpringDataComentarioRepository;
import com.cale.demo.infrastructure.persistence.entity.post.PostJPAEntity;
import com.cale.demo.infrastructure.persistence.entity.post.SpringDataPostRepository;
import com.cale.demo.infrastructure.persistence.entity.usuario.SpringDataUsuarioRepository;
import com.cale.demo.infrastructure.persistence.entity.usuario.UsuarioJPAEntity;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Repository
public class ComentarioRepositoryAdapter implements ComentarioRepositoryPort {

    private final SpringDataComentarioRepository comentarioRepository;
    private final SpringDataPostRepository postRepository;
    private final SpringDataUsuarioRepository usuarioRepository;

    public ComentarioRepositoryAdapter(SpringDataComentarioRepository comentarioRepository,
                                       SpringDataPostRepository postRepository,
                                       SpringDataUsuarioRepository usuarioRepository) {
        this.comentarioRepository = comentarioRepository;
        this.postRepository = postRepository;
        this.usuarioRepository = usuarioRepository;
    }


    @Override
    public void eliminarComentario(long id) {
        comentarioRepository.deleteById(id);
    }

    @Override
    @Transactional
    public Comentario editarComentario(String comentario, Long id) {
        ComentarioJPAEntity comentarioJPAEntityEditado =
                comentarioRepository.findById(id)
                        .orElseThrow(() ->
                                new RecursoNoEncontradoException(
                                        "No existe comentario con el id: " + id
                                )
                        );

        comentarioJPAEntityEditado.setComentario(comentario);

        comentarioJPAEntityEditado = this.comentarioRepository.save(comentarioJPAEntityEditado);

        Usuario usuario = toDomain(comentarioJPAEntityEditado.getUsuario());

        PostJPAEntity postJPAEntity = comentarioJPAEntityEditado.getPost();

        Post post = toDomain(postJPAEntity);

        return new Comentario(comentarioJPAEntityEditado.getId(),comentarioJPAEntityEditado.getComentario(),
                usuario,post);
    }

    @Override
    public Usuario obtenerAutorDelComentario(long comentarioId) {
        ComentarioJPAEntity comentarioJPAEntity =
                comentarioRepository.findById(comentarioId)
                        .orElseThrow(() ->
                                new RecursoNoEncontradoException(
                                        "No existe comentario con el id: " + comentarioId
                                )
                        );

        return toDomain(comentarioJPAEntity.getUsuario());
    }

    @Override
    @Transactional
    public Comentario crearComentario(Long postId, String comentario, Usuario usuario) {

        PostJPAEntity postJPAEntity =
                this.postRepository.findById(postId)
                        .orElseThrow(() ->
                                new RecursoNoEncontradoException(
                                        "No existe post con el id: " + postId
                                )
                        );

        UsuarioJPAEntity usuarioEntity =
                this.usuarioRepository.getReferenceById(usuario.getId());

        ComentarioJPAEntity comentarioJPAEntity = new ComentarioJPAEntity();
        comentarioJPAEntity.setComentario(comentario);
        comentarioJPAEntity.setPost(postJPAEntity);
        comentarioJPAEntity.setUsuario(usuarioEntity);

        comentarioJPAEntity =
                this.comentarioRepository.save(comentarioJPAEntity);

        Post post = toDomain(postJPAEntity);

        return new Comentario(
                comentarioJPAEntity.getId(),
                comentarioJPAEntity.getComentario(),
                usuario,
                post
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<Comentario> obtenerComentariosPorPostId(Long postId) {

        if (!this.postRepository.existsById(postId)) {
            throw new RecursoNoEncontradoException(
                    "No existe post con el id: " + postId
            );
        }

        List<ComentarioJPAEntity> comentarios =
                this.comentarioRepository.findByPostId(postId);

        List<Comentario> resultado = new ArrayList<>();

        for (ComentarioJPAEntity comentarioEntity : comentarios) {

            // Usuario que escribió el comentario
            Usuario usuario = toDomain(comentarioEntity.getUsuario());

            // Post al que pertenece el comentario
            PostJPAEntity postEntity = comentarioEntity.getPost();

            Post post = toDomain(postEntity);

            // Comentario de dominio
            Comentario comentario = new Comentario(
                    comentarioEntity.getId(),
                    comentarioEntity.getComentario(),
                    usuario,
                    post
            );
            resultado.add(comentario);
        }
        return resultado;
    }

    private Usuario toDomain(UsuarioJPAEntity entity) {
        return new Usuario(
                entity.getId(),
                entity.getNombre(),
                entity.getEmail(),
                entity.getPrioridad(),
                entity.getApellido()
        );
    }

    private Categoria toDomain(CategoriaJPAEntity entity) {
        return new Categoria(
                entity.getId(),
                entity.getNombre()
        );
    }

    private Post toDomain(PostJPAEntity entity) {

        Usuario usuario = toDomain(entity.getUsuario());

        Set<Categoria> categorias = new HashSet<>();

        for (CategoriaJPAEntity categoriaEntity : entity.getCategorias()) {
            categorias.add(toDomain(categoriaEntity));
        }

        Post post = new Post(
                entity.getTitulo(),
                entity.getDescripcion(),
                usuario,
                categorias
        );

        post.setId(entity.getId());

        return post;
    }
}
