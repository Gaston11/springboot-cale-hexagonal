package com.cale.demo.infrastructure.adapter.out;

import com.cale.demo.application.port.out.post.PostRepositoryPort;
import com.cale.demo.domain.Categoria;
import com.cale.demo.domain.Post;
import com.cale.demo.domain.Usuario;
import com.cale.demo.exepciones.RecursoNoEncontradoException;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.PostResponseDto;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.UsuarioResponseDto;
import com.cale.demo.infrastructure.persistence.entity.categoria.SpringDataCategoriaRepository;
import com.cale.demo.infrastructure.persistence.entity.post.PostJPAEntity;
import com.cale.demo.infrastructure.persistence.entity.post.SpringDataPostRepository;
import com.cale.demo.infrastructure.persistence.entity.usuario.SpringDataUsuarioRepository;
import com.cale.demo.infrastructure.persistence.entity.usuario.UsuarioJPAEntity;
import com.cale.demo.infrastructure.persistence.entity.categoria.CategoriaJPAEntity;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Repository
public class PostRepositoryAdapter implements PostRepositoryPort {

    private final SpringDataPostRepository postRepository;
    private final SpringDataUsuarioRepository usuarioRepository;
    private final SpringDataCategoriaRepository categoriaRepository;

    public PostRepositoryAdapter(
            SpringDataPostRepository postRepository,
            SpringDataUsuarioRepository usuarioRepository,
            SpringDataCategoriaRepository categoriaRepository) {

        this.postRepository = postRepository;
        this.usuarioRepository = usuarioRepository;
        this.categoriaRepository = categoriaRepository;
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
    public Page<Post> findByTituloContainingIgnoreCase(Pageable pageable, String titulo) {
        return null;
    }

    @Override
    public Page<Post> findByUsuarioId(Pageable pageable, Long usuarioId) {
        return null;
    }

    @Override
    public Page<Post> findAll(Pageable pageable) {
        Page<PostJPAEntity> postJPAEntityPage = this.postRepository.findAll(pageable);

        Page<Post> postPage = postJPAEntityPage.map( postJPAEntity -> {
            Post post = new Post(postJPAEntity.getTitulo(),
                    postJPAEntity.getDescripcion(),
                    this.convertirUsuarioJPAEntityAUsuario(postJPAEntity.getUsuario()),
                    this.convertirCategoriasJPAEntityACategoria(postJPAEntity.getCategorias()));
            return post;
        });
        return postPage;
    }

    @Override
    public PostResponseDto findPostById(Long id) {
        PostJPAEntity postJPAEntity = this.postRepository.findById(id).orElseThrow(() ->
                new RecursoNoEncontradoException("Post no encontrado con id: " + id));

        PostResponseDto postResponseDto = new PostResponseDto();
        postResponseDto.setTitulo(postJPAEntity.getTitulo());
        postResponseDto.setDescripcion(postJPAEntity.getDescripcion());
        UsuarioResponseDto usuarioResponseDto = new UsuarioResponseDto();
        usuarioResponseDto.setId(postJPAEntity.getUsuario().getId());
        usuarioResponseDto.setNombre(postJPAEntity.getUsuario().getNombre());
        usuarioResponseDto.setFechaActualizacion(postJPAEntity.getUsuario().getFechaModificacion());
        usuarioResponseDto.setFechaCreacion(postJPAEntity.getUsuario().getFechaCreacion());

        postResponseDto.setUsuario(usuarioResponseDto);

        postResponseDto.setId(postJPAEntity.getId());
        postResponseDto.setFechaActualizacion(postJPAEntity.getFechaModificacion());
        postResponseDto.setFechaCreacion(postJPAEntity.getFechaCreacion());

        Set<String> categorias = new HashSet<>();
        Set<CategoriaJPAEntity> categoriasEntity = postJPAEntity.getCategorias();
        for (CategoriaJPAEntity categoriaEntity : categoriasEntity) {
            categorias.add(categoriaEntity.getNombre());
        }
        postResponseDto.setNombreCategorias(categorias);

        return postResponseDto;
    }

    private Usuario convertirUsuarioJPAEntityAUsuario(UsuarioJPAEntity usuarioJPAEntity) {
        return new Usuario(usuarioJPAEntity.getId(),usuarioJPAEntity.getNombre(),
                usuarioJPAEntity.getEmail(),usuarioJPAEntity.getPrioridad(),
                usuarioJPAEntity.getApellido());

    }

    private Set<Categoria> convertirCategoriasJPAEntityACategoria(Set<CategoriaJPAEntity> categoriasJPAEntity) {
        Set<Categoria> categorias =  new HashSet<>();
        for (CategoriaJPAEntity entity : categoriasJPAEntity) {
            categorias.add(new Categoria(entity.getNombre()));
        }
        return categorias;
    }
}