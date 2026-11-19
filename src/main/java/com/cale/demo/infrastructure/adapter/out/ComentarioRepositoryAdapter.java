package com.cale.demo.infrastructure.adapter.out;

import com.cale.demo.application.port.out.comentario.ComentarioRepositoryPort;
import com.cale.demo.domain.Categoria;
import com.cale.demo.domain.Comentario;
import com.cale.demo.domain.Post;
import com.cale.demo.domain.Usuario;
import com.cale.demo.excepciones.RecursoNoEncontradoException;
import com.cale.demo.infrastructure.persistence.entity.categoria.CategoriaJPAEntity;
import com.cale.demo.infrastructure.persistence.entity.comentario.ComentarioJPAEntity;
import com.cale.demo.infrastructure.persistence.entity.comentario.SpringDataComentarioRepository;
import com.cale.demo.infrastructure.persistence.entity.post.PostJPAEntity;
import com.cale.demo.infrastructure.persistence.entity.post.SpringDataPostRepository;
import com.cale.demo.infrastructure.persistence.entity.usuario.SpringDataUsuarioRepository;
import com.cale.demo.infrastructure.persistence.entity.usuario.UsuarioJPAEntity;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class ComentarioRepositoryAdapter implements ComentarioRepositoryPort {

    final SpringDataComentarioRepository comentarioRepositoryPort;
    final SpringDataPostRepository postRepositoryPort;
    final SpringDataUsuarioRepository usuarioRepositoryPort;

    public ComentarioRepositoryAdapter(SpringDataComentarioRepository  comentarioRepositoryPort,
                                       SpringDataPostRepository postRepositoryPort,
                                       SpringDataUsuarioRepository usuarioRepositoryPort) {
        this.comentarioRepositoryPort = comentarioRepositoryPort;
        this.postRepositoryPort = postRepositoryPort;
        this.usuarioRepositoryPort = usuarioRepositoryPort;
    }


    @Override
    public void eliminarComentario(long id) {
        if (!this.comentarioRepositoryPort.existsById(id)) {
            throw new RecursoNoEncontradoException("No existe comentario con el id: " + id);
        }
        this.comentarioRepositoryPort.deleteById(id);
    }

    @Override
    public Comentario editarComentario(String comentario, Long id) {
        if (!this.comentarioRepositoryPort.existsById(id)) {
            throw new RecursoNoEncontradoException("No existe comentario con el id: " + id);
        }

        Optional<ComentarioJPAEntity> comentarioJPAEntity = this.comentarioRepositoryPort.findById(id);
        ComentarioJPAEntity comentarioJPAEntityEditado = comentarioJPAEntity.get();
        comentarioJPAEntityEditado.setComentario(comentario);

        comentarioJPAEntityEditado = this.comentarioRepositoryPort.save(comentarioJPAEntityEditado);
        UsuarioJPAEntity usuarioJPAEntity = this.usuarioRepositoryPort.getReferenceById(comentarioJPAEntityEditado.getUsuario().getId());

        Usuario usuario = new Usuario(usuarioJPAEntity.getId(),usuarioJPAEntity.getNombre(),
                usuarioJPAEntity.getEmail(),usuarioJPAEntity.getPrioridad(),usuarioJPAEntity.getApellido());

        PostJPAEntity postJPAEntity =  this.postRepositoryPort.getReferenceById(comentarioJPAEntityEditado.getPost().getId());
        UsuarioJPAEntity usuarioJPAEntityPost = postJPAEntity.getUsuario();
        Usuario usuarioPost = new Usuario(usuarioJPAEntityPost.getId(),usuarioJPAEntityPost.getNombre(),
                usuarioJPAEntityPost.getEmail(),usuarioJPAEntityPost.getPrioridad(),usuarioJPAEntityPost.getApellido());

        Set<CategoriaJPAEntity> categoriasJPAEntity = postJPAEntity.getCategorias();

        Set<Categoria> categorias =  new HashSet<>();
        for (CategoriaJPAEntity entity : categoriasJPAEntity) {
            categorias.add(new Categoria(entity.getNombre()));
        }

        Post post = new Post(postJPAEntity.getTitulo(),postJPAEntity.getDescripcion(),
                usuarioPost,categorias);

        return new Comentario(comentarioJPAEntityEditado.getId(),comentarioJPAEntityEditado.getComentario(),
                usuario,post);
    }

    @Override
    public Usuario obtenerUsuario(long id) {
        if (!this.comentarioRepositoryPort.existsById(id)) {
            throw new RecursoNoEncontradoException("No existe comentario con el id: " + id);
        }

        Optional<ComentarioJPAEntity> comentarioJPAEntity = this.comentarioRepositoryPort.findById(id);

        UsuarioJPAEntity usuarioJPAEntity = comentarioJPAEntity.get().getUsuario();
        Usuario usuario = new Usuario(usuarioJPAEntity.getId(),usuarioJPAEntity.getNombre(),
                usuarioJPAEntity.getEmail(),usuarioJPAEntity.getPrioridad(),usuarioJPAEntity.getApellido());

        return usuario;
    }

    @Override
    public Comentario crearComentario(Long postId, String comentario, Usuario usuario) {

        PostJPAEntity postJPAEntity =
                this.postRepositoryPort.getReferenceById(postId);

        UsuarioJPAEntity usuarioEntity =
                this.usuarioRepositoryPort.getReferenceById(usuario.getId());

        ComentarioJPAEntity comentarioJPAEntity = new ComentarioJPAEntity();
        comentarioJPAEntity.setComentario(comentario);
        comentarioJPAEntity.setPost(postJPAEntity);
        comentarioJPAEntity.setUsuario(usuarioEntity);

        comentarioJPAEntity =
                this.comentarioRepositoryPort.save(comentarioJPAEntity);

        Post post = new Post(
                postJPAEntity.getTitulo(),
                postJPAEntity.getDescripcion(),
                usuario,
                new HashSet<>()
        );

        return new Comentario(
                comentarioJPAEntity.getId(),
                comentarioJPAEntity.getComentario(),
                usuario,
                post
        );
    }

    @Override
    public List<Comentario> obtenerComentariosPorPostId(Long postId) {

        if (!this.postRepositoryPort.existsById(postId)) {
            throw new RecursoNoEncontradoException(
                    "No existe post con el id: " + postId
            );
        }

        List<ComentarioJPAEntity> comentarios =
                this.comentarioRepositoryPort.findByPostId(postId);

        List<Comentario> resultado = new ArrayList<>();

        for (ComentarioJPAEntity comentarioEntity : comentarios) {

            // Usuario que escribió el comentario
            UsuarioJPAEntity usuarioEntity = comentarioEntity.getUsuario();

            Usuario usuario = new Usuario(
                    usuarioEntity.getId(),
                    usuarioEntity.getNombre(),
                    usuarioEntity.getEmail(),
                    usuarioEntity.getPrioridad(),
                    usuarioEntity.getApellido()
            );

            // Post al que pertenece el comentario
            PostJPAEntity postEntity = comentarioEntity.getPost();

            UsuarioJPAEntity usuarioPostEntity = postEntity.getUsuario();

            Usuario usuarioPost = new Usuario(
                    usuarioPostEntity.getId(),
                    usuarioPostEntity.getNombre(),
                    usuarioPostEntity.getEmail(),
                    usuarioPostEntity.getPrioridad(),
                    usuarioPostEntity.getApellido()
            );

            // Categorías del post
            Set<Categoria> categorias = new HashSet<>();

            for (CategoriaJPAEntity categoriaEntity : postEntity.getCategorias()) {
                categorias.add(new Categoria(
                        categoriaEntity.getId(),
                        categoriaEntity.getNombre()
                ));
            }

            Post post = new Post(
                    postEntity.getTitulo(),
                    postEntity.getDescripcion(),
                    usuarioPost,
                    categorias
            );

            post.setId(postEntity.getId());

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

}
