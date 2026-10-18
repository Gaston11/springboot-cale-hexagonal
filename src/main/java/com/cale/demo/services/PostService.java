package com.cale.demo.services;

import com.cale.demo.domain.*;
import com.cale.demo.exepciones.NoAutorizadoException;
import com.cale.demo.exepciones.OperacionInvalidaException;
import com.cale.demo.exepciones.RecursoNoEncontradoException;
import com.cale.demo.infrastructure.adapter.in.web.dto.request.ComentarioRequestDto;
import com.cale.demo.infrastructure.adapter.in.web.dto.request.PostRequestDto;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.ComentarioResponseDto;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.PageResponse;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.PostResponseDto;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.UsuarioResponseDto;
import com.cale.demo.repositories.CategoriaRepository;
import com.cale.demo.repositories.ComentarioRepository;
import com.cale.demo.repositories.PostRepository;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class PostService {

    /*
    private final PostRepository postRepository;
    private final CategoriaRepository categoriaRepository;
    private final CurrentUserService currentUserService;
    private final ComentarioRepository comentarioRepository;

    public PostService(PostRepository postRepository, CategoriaRepository categoriaRepository, CurrentUserService currentUserService, ComentarioRepository comentarioRepository) {
        this.postRepository = postRepository;
        this.categoriaRepository = categoriaRepository;
        this.currentUserService = currentUserService;
        this.comentarioRepository = comentarioRepository;
    }

    public PageResponse<PostResponseDto> obtenerPosts(Pageable pageable, String titulo, Long usuarioId) {
        Page<Post> pagina;

        if (titulo != null && !titulo.isBlank()) {
            pagina = postRepository.findByTituloContainingIgnoreCase(pageable, titulo);
        } else if (usuarioId != null) {
            pagina = postRepository.findByUsuarioId(pageable, usuarioId);
        } else {
            pagina = postRepository.findAll(pageable);
        }

        return new PageResponse<>(
                pagina.getContent().stream().map(this::convertirADto).toList(),
                pagina.getNumber(),
                pagina.getSize(),
                pagina.getTotalElements(),
                pagina.getTotalPages()
        );
    }

    public PostResponseDto guardarPost(PostRequestDto postRequestDto) {
        Usuario usuario = this.currentUserService.getCurrentUser();

        Post post = new Post();
        post.setTitulo(postRequestDto.getTitulo());
        post.setDescripcion(postRequestDto.getDescripcion());

        post.setUsuario(usuario);

        Set<Long> categoriaModelSet = postRequestDto.getCategoriaIds();
        if (categoriaModelSet.isEmpty()) {
            throw new OperacionInvalidaException("El post debe tener al menos una categoria");
        }

        Set<Categoria> categorias = categoriaModelSet.stream()
                .map(this::buscarCategoriaPorId)
                .collect(Collectors.toSet());

        post.setCategorias(categorias);
        return convertirADto(postRepository.save(post));
    }

    private Categoria buscarCategoriaPorId(Long id){
       return categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe categoria con el id " + id));
    }

    private PostResponseDto convertirADto(Post post) {
        UsuarioResponseDto usuarioResponseDto = new UsuarioResponseDto();
        PostResponseDto postResponseDto = new PostResponseDto();
        postResponseDto.setId(post.getId());
        postResponseDto.setTitulo(post.getTitulo());
        postResponseDto.setDescripcion(post.getDescripcion());
        usuarioResponseDto.setNombre(post.getUsuario().getNombre());
        usuarioResponseDto.setId(post.getUsuario().getId());
        postResponseDto.setUsuario(usuarioResponseDto);
        postResponseDto.setFechaCreacion(post.getFechaCreacion());
        postResponseDto.setFechaActualizacion(post.getFechaModificacion());
        postResponseDto.setNombreCategorias(
                post.getCategorias()
                        .stream()
                        .map(Categoria::getNombre)
                        .collect(Collectors.toSet())
        );

        return postResponseDto;
    }

    public PostResponseDto obtenerPostPorID(Long id) {
        return convertirADto(obtenerPostModelPorID(id));
    }

    private Post obtenerPostModelPorID(Long id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Post no encontrado con ID: " + id));
    }

    public void eliminarPost(Long id) {
        Usuario usuario = this.currentUserService.getCurrentUser();
        Post postActual = obtenerPostModelPorID(id);

        if ((!postActual.getUsuario().getId().equals(usuario.getId()))
                && (usuario.getRol() != Rol.ADMIN) ) {
            throw new NoAutorizadoException("No puedes eliminar este post");
        }

        postRepository.deleteById(id);
    }

    public PostResponseDto actualizarPost(@Valid PostRequestDto postRequestDto, Long id) {
        Usuario usuario = this.currentUserService.getCurrentUser();

        Post postActual = obtenerPostModelPorID(id);

        if ((!postActual.getUsuario().getId().equals(usuario.getId()))
                && (usuario.getRol() != Rol.ADMIN) ) {
            throw new NoAutorizadoException("No puedes editar este post");
        }

        if (postRequestDto.getCategoriaIds().isEmpty()) {
            throw new OperacionInvalidaException(
                    "El post debe tener al menos una categoria"
            );
        }

        postActual.setTitulo(postRequestDto.getTitulo());
        postActual.setDescripcion(postRequestDto.getDescripcion());
        Set<Categoria> categorias = postRequestDto.getCategoriaIds().stream()
                .map(this::buscarCategoriaPorId)
                .collect(Collectors.toSet());

        postActual.setCategorias(categorias);

        return convertirADto(postRepository.save(postActual));
    }

    public ComentarioResponseDto guardarComentario(Long id, ComentarioRequestDto comentarioRequestDto) {
        Usuario usuario = this.currentUserService.getCurrentUser();
        Post postActual = obtenerPostModelPorID(id);
        Comentario comentario = new Comentario();
        ComentarioResponseDto comentarioResponseDto = new ComentarioResponseDto();

        comentario.setPost(postActual);
        comentario.setComentario(comentarioRequestDto.getComentario());
        comentario.setUsuario(usuario);
        this.comentarioRepository.save(comentario);
        comentarioResponseDto.setComentario(comentario.getComentario());
        comentarioResponseDto.setId(comentario.getId());
        comentarioResponseDto.setFechaCreacion(comentario.getFechaCreacion());
        comentarioResponseDto.setFechaActualizacion(comentario.getFechaModificacion());

        return comentarioResponseDto;
    }

    public List<ComentarioResponseDto> obtenerComentarios(Long id) {
        List<ComentarioResponseDto> comentarioResponseDtos = new ArrayList<>();

        obtenerPostModelPorID(id);

        Set<Comentario> comentarioSet =
                comentarioRepository.findByPostId(id);
        for (Comentario comentario : comentarioSet) {
            ComentarioResponseDto comentarioResponseDto = new ComentarioResponseDto();
            comentarioResponseDto.setComentario(comentario.getComentario());
            comentarioResponseDto.setId(comentario.getId());
            comentarioResponseDto.setFechaCreacion(comentario.getFechaCreacion());
            comentarioResponseDto.setFechaActualizacion(comentario.getFechaModificacion());
            comentarioResponseDtos.add(comentarioResponseDto);
        }
        return comentarioResponseDtos;
    }

     */
}
