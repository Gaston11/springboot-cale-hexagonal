package com.cale.demo.infrastructure.adapter.out;

import com.cale.demo.application.pagination.PageQuery;
import com.cale.demo.application.pagination.PageResult;
import com.cale.demo.application.port.out.post.PostRepositoryPort;
import com.cale.demo.domain.Categoria;
import com.cale.demo.domain.Comentario;
import com.cale.demo.domain.Post;
import com.cale.demo.domain.Usuario;
import com.cale.demo.excepciones.RecursoNoEncontradoException;
import com.cale.demo.infrastructure.persistence.entity.categoria.SpringDataCategoriaRepository;
import com.cale.demo.infrastructure.persistence.entity.comentario.ComentarioJPAEntity;
import com.cale.demo.infrastructure.persistence.entity.comentario.SpringDataComentarioRepository;
import com.cale.demo.infrastructure.persistence.entity.post.PostJPAEntity;
import com.cale.demo.infrastructure.persistence.entity.post.SpringDataPostRepository;
import com.cale.demo.infrastructure.persistence.entity.usuario.SpringDataUsuarioRepository;
import com.cale.demo.infrastructure.persistence.entity.usuario.UsuarioJPAEntity;
import com.cale.demo.infrastructure.persistence.entity.categoria.CategoriaJPAEntity;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Repository
public class PostRepositoryAdapter implements PostRepositoryPort {

    private final SpringDataPostRepository postRepository;
    private final SpringDataUsuarioRepository usuarioRepository;
    private final SpringDataCategoriaRepository categoriaRepository;
    private final SpringDataComentarioRepository comentarioRepository;

    public PostRepositoryAdapter(
            SpringDataPostRepository postRepository,
            SpringDataUsuarioRepository usuarioRepository,
            SpringDataCategoriaRepository categoriaRepository,
            SpringDataComentarioRepository comentarioRepository) {

        this.postRepository = postRepository;
        this.usuarioRepository = usuarioRepository;
        this.categoriaRepository = categoriaRepository;
        this.comentarioRepository = comentarioRepository;
    }

    @Override
    public Post createPost(Post post) {

        PostJPAEntity entity = new PostJPAEntity();
        entity.setTitulo(post.getTitulo());
        entity.setDescripcion(post.getDescripcion());
        UsuarioJPAEntity usuario = usuarioRepository
                .getReferenceById(post.getUsuario().getId());

        entity.setUsuario(usuario);

        Set<CategoriaJPAEntity> categorias = post.getCategorias()
                .stream()
                .map(categoria ->
                        categoriaRepository.getReferenceById(categoria.getId()))
                .collect(Collectors.toSet());

        entity.setCategorias(categorias);
        PostJPAEntity savedEntity = postRepository.save(entity);
        post.setId(savedEntity.getId());
        return post;
    }

    @Override
    public PageResult<Post> findByTituloContainingIgnoreCase(
            PageQuery pageQuery,
            String titulo) {

        Pageable pageable = PageRequest.of(
                pageQuery.getPage(),
                pageQuery.getSize()
        );

        Page<PostJPAEntity> postPage =
                postRepository.findByTituloContainingIgnoreCase(titulo, pageable);

        List<Post> posts = postPage.map(entity -> {
            Post post = new Post(
                    entity.getTitulo(),
                    entity.getDescripcion(),
                    convertirUsuarioJPAEntityAUsuario(entity.getUsuario()),
                    convertirCategoriasJPAEntityACategoria(entity.getCategorias())
            );

            post.setId(entity.getId());
            return post;
        }).getContent();

        return new PageResult<>(
                posts,
                postPage.getNumber(),
                postPage.getSize(),
                postPage.getTotalElements(),
                postPage.getTotalPages()
        );
    }

    @Override
    public PageResult<Post> findByUsuarioId(PageQuery pageQuery, Long usuarioId) {

        Pageable pageable = PageRequest.of(
                pageQuery.getPage(),
                pageQuery.getSize()
        );

        Page<PostJPAEntity> postPage =
                postRepository.findByUsuarioId(usuarioId, pageable);

        List<Post> posts = postPage.map(entity -> {
            Post post = new Post(
                    entity.getTitulo(),
                    entity.getDescripcion(),
                    convertirUsuarioJPAEntityAUsuario(entity.getUsuario()),
                    convertirCategoriasJPAEntityACategoria(entity.getCategorias())
            );

            post.setId(entity.getId());
            return post;
        }).getContent();

        return new PageResult<>(
                posts,
                postPage.getNumber(),
                postPage.getSize(),
                postPage.getTotalElements(),
                postPage.getTotalPages()
        );
    }

    @Override
    public PageResult<Post> findAll(PageQuery pageQuery) {

        Pageable pageable = PageRequest.of(
                pageQuery.getPage(),
                pageQuery.getSize()
        );

        Page<PostJPAEntity> postJPAEntityPage =
                postRepository.findAll(pageable);

        List<Post> posts = postJPAEntityPage.map(entity -> {
            Post post = new Post(
                    entity.getTitulo(),
                    entity.getDescripcion(),
                    convertirUsuarioJPAEntityAUsuario(entity.getUsuario()),
                    convertirCategoriasJPAEntityACategoria(entity.getCategorias())
            );

            post.setId(entity.getId());
            return post;
        }).getContent();

        return new PageResult<>(
                posts,
                postJPAEntityPage.getNumber(),
                postJPAEntityPage.getSize(),
                postJPAEntityPage.getTotalElements(),
                postJPAEntityPage.getTotalPages()
        );
    }

    @Override
    public Post findPostById(Long id) {
        PostJPAEntity postJPAEntity = this.postRepository.findById(id).orElseThrow(() ->
                new RecursoNoEncontradoException("Post no encontrado con id: " + id));

        UsuarioJPAEntity usuarioJPAEntity = postJPAEntity.getUsuario();
        Usuario usuario = new Usuario(usuarioJPAEntity.getId(),usuarioJPAEntity.getNombre(),
                usuarioJPAEntity.getEmail(),usuarioJPAEntity.getPrioridad(),usuarioJPAEntity.getApellido());


        Set<Categoria> categorias = new HashSet<>();
        Set<CategoriaJPAEntity> categoriasEntity = postJPAEntity.getCategorias();
        for (CategoriaJPAEntity categoriaEntity : categoriasEntity) {
            categorias.add(new Categoria(categoriaEntity.getId(),categoriaEntity.getNombre()));
        }

        Post post = new Post(postJPAEntity.getTitulo(),postJPAEntity.getDescripcion(),
                usuario,categorias);
        post.setId(postJPAEntity.getId());
        return post;
    }

    @Override
    public void eliminarPost(Long id) {
        if (!postRepository.existsById(id)) {
            throw new RecursoNoEncontradoException(
                    "Post no encontrado con id: " + id
            );
        }
        this.postRepository.deleteById(id);
    }

    @Override
    public Post actualizarPost(Post post) {

        UsuarioJPAEntity usuarioJPAEntity =
                usuarioRepository.getReferenceById(post.getUsuario().getId());

        Set<CategoriaJPAEntity> categorias = post.getCategorias().stream()
                .map(categoria ->
                        categoriaRepository.getReferenceById(categoria.getId()))
                .collect(Collectors.toSet());

        PostJPAEntity entity = new PostJPAEntity();
        entity.setId(post.getId());
        entity.setTitulo(post.getTitulo());
        entity.setDescripcion(post.getDescripcion());
        entity.setUsuario(usuarioJPAEntity);
        entity.setCategorias(categorias);

        PostJPAEntity postActualizado = postRepository.save(entity);

        return convertirPostJPAEntityAPost(
                postActualizado,
                post.getUsuario(),
                post.getCategorias()
        );
    }

    @Override
    public Comentario crearComentario(Long id,String comentario, Usuario usuario) {
        PostJPAEntity postJPAEntity = this.postRepository.getReferenceById(id);

        ComentarioJPAEntity comentarioJPAEntity = new ComentarioJPAEntity();
        comentarioJPAEntity.setComentario(comentario);
        comentarioJPAEntity.setPost(postJPAEntity);
        UsuarioJPAEntity usuarioEntity =
                usuarioRepository.getReferenceById(usuario.getId());

        comentarioJPAEntity.setUsuario(usuarioEntity);

        Set<CategoriaJPAEntity> categoriasJPAEntity = postJPAEntity.getCategorias();
        Set<Categoria> categorias = new HashSet<Categoria>();
        for (CategoriaJPAEntity categoriaJPAEntity : categoriasJPAEntity) {
            Categoria categoria = new Categoria(categoriaJPAEntity.getId(),categoriaJPAEntity.getNombre());
            categorias.add(categoria);
        }

        comentarioJPAEntity = this.comentarioRepository.save(comentarioJPAEntity);
        Post post = new Post(postJPAEntity.getTitulo(),postJPAEntity.getDescripcion(),
                usuario,categorias);

        return new Comentario(comentarioJPAEntity.getId(),comentarioJPAEntity.getComentario(),
                usuario,post);
    }

    @Override
    public List<Comentario> obtenerComentarios(Long id) {

        if (!this.postRepository.existsById(id)) {
            throw new RecursoNoEncontradoException("No existe post con el id: " + id);
        }

        PostJPAEntity postJPAEntity = this.postRepository.getReferenceById(id);
        UsuarioJPAEntity usuarioJPAEntity = postJPAEntity.getUsuario();
        Usuario usuario = new Usuario(usuarioJPAEntity.getId(),usuarioJPAEntity.getNombre(),
                usuarioJPAEntity.getEmail(),usuarioJPAEntity.getPrioridad(),usuarioJPAEntity.getApellido());

        Set<CategoriaJPAEntity> categoriasJPAEntity = postJPAEntity.getCategorias();
        Set<Categoria> categorias = new HashSet<Categoria>();
        for (CategoriaJPAEntity categoriaJPAEntity : categoriasJPAEntity) {
            Categoria categoria = new Categoria(categoriaJPAEntity.getId(),categoriaJPAEntity.getNombre());
            categorias.add(categoria);
        }
        Post post = new Post(postJPAEntity.getTitulo(),postJPAEntity.getDescripcion(),
                usuario,categorias);

        List<ComentarioJPAEntity> comentarioJPAEntityList = this.comentarioRepository.findByPostId(id);

        List<Comentario> comentarioList = new ArrayList<>();

        for (ComentarioJPAEntity comentarioJPAEntity : comentarioJPAEntityList) {

            Usuario user = convertirUsuarioJPAEntityAUsuario(
                    comentarioJPAEntity.getUsuario()
            );

            Comentario comentario = new Comentario(
                    comentarioJPAEntity.getId(),
                    comentarioJPAEntity.getComentario(),
                    user,
                    post
            );

            comentarioList.add(comentario);
        }

        return comentarioList;
    }

    private Usuario convertirUsuarioJPAEntityAUsuario(UsuarioJPAEntity usuarioJPAEntity) {
        return new Usuario(usuarioJPAEntity.getId(),usuarioJPAEntity.getNombre(),
                usuarioJPAEntity.getEmail(),usuarioJPAEntity.getPrioridad(),
                usuarioJPAEntity.getApellido());

    }

    private Set<Categoria> convertirCategoriasJPAEntityACategoria(Set<CategoriaJPAEntity> categoriasJPAEntity) {
        Set<Categoria> categorias =  new HashSet<>();
        for (CategoriaJPAEntity entity : categoriasJPAEntity) {
            categorias.add(new Categoria(entity.getId(), entity.getNombre()));
        }
        return categorias;
    }

    private Post convertirPostJPAEntityAPost(PostJPAEntity postJPAEntity, Usuario usuario, Set<Categoria> categorias) {
        Post post =  new Post(postJPAEntity.getTitulo(),postJPAEntity.getDescripcion(),
                usuario,categorias);
        post.setId(postJPAEntity.getId());
        return post;
    }
}