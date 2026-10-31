package com.cale.demo.infrastructure.adapter.in.web;

import com.cale.demo.application.port.in.post.CrearComentarioUseCase;
import com.cale.demo.application.port.in.post.ObtenerComentariosUseCase;
import com.cale.demo.application.port.in.post.ActualizarPostUseCase;
import com.cale.demo.application.port.in.post.CrearPostUseCase;
import com.cale.demo.application.port.in.post.EliminarPostUseCase;
import com.cale.demo.application.port.in.post.ObtenerPostsUseCase;
import com.cale.demo.domain.Categoria;
import com.cale.demo.domain.Comentario;
import com.cale.demo.domain.Post;
import com.cale.demo.exepciones.ErrorResponse;
import com.cale.demo.infrastructure.adapter.in.web.dto.request.ComentarioRequestDto;
import com.cale.demo.infrastructure.adapter.in.web.dto.request.PostRequestDto;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.ComentarioResponseDto;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.PageResponse;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.PostResponseDto;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.UsuarioResponseDto;
import com.cale.demo.services.PostService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/post")
@Tag(
        name = "Post",
        description = "Endpoints para los post y comentarios de estos."
)
@SecurityRequirement(name = "bearerAuth")
public class PostController {

    final CrearPostUseCase crearPostUseCase;
    final ObtenerPostsUseCase obtenerPostsUseCase;
    final EliminarPostUseCase eliminarPostUseCase;
    final ActualizarPostUseCase actualizarPostUseCase;
    final CrearComentarioUseCase crearComentarioUseCase;
    final ObtenerComentariosUseCase obtenerComentariosUseCase;

    public PostController(CrearPostUseCase crearPostUseCase,  ObtenerPostsUseCase obtenerPostsUseCase,
                          EliminarPostUseCase eliminarPostUseCase, ActualizarPostUseCase actualizarPostUseCase,
                          CrearComentarioUseCase crearComentarioUseCase,
                          ObtenerComentariosUseCase obtenerComentariosUseCase) {
        this.crearPostUseCase = crearPostUseCase;
        this.obtenerPostsUseCase = obtenerPostsUseCase;
        this.eliminarPostUseCase = eliminarPostUseCase;
        this.actualizarPostUseCase = actualizarPostUseCase;
        this.crearComentarioUseCase = crearComentarioUseCase;
        this.obtenerComentariosUseCase = obtenerComentariosUseCase;
    }

    @Autowired
    private PostService postService;

    @Operation(
            summary = "Obtener posts",
            description = "Devuelve los posts de forma paginada y permite filtrar por título o usuario."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Posts obtenidos correctamente",
                    content = @Content(schema = @Schema(implementation = PageResponse.class))
            )
    })
    @GetMapping
    public PageResponse<PostResponseDto> obtenerPosts(
            @ParameterObject
            @PageableDefault(page = 0, size = 10)
            Pageable pageable,
            @RequestParam(required = false) String titulo,
            @RequestParam(required = false) Long usuarioId
            ) {

        Page<Post> postPage = this.obtenerPostsUseCase.obtenerPosts(pageable, titulo, usuarioId);

        PageResponse<PostResponseDto> response = new PageResponse<>();

        List<PostResponseDto> postResponseDtoList = new ArrayList<>();

        for (Post post: postPage.getContent() ){
            UsuarioResponseDto usuarioResponseDto = new UsuarioResponseDto();
            usuarioResponseDto.setNombre(post.getUsuario().getNombre());
            usuarioResponseDto.setId(post.getUsuario().getId());

            Set<String> nombreCategorias = new HashSet<>();
            for (Categoria categoria : post.getCategorias()) {
                nombreCategorias.add(categoria.getNombre());
            }

            PostResponseDto postResponseDto = new PostResponseDto();
            postResponseDto.setId(post.getId());
            postResponseDto.setTitulo(post.getTitulo());
            postResponseDto.setNombreCategorias(nombreCategorias);
            //postResponseDto.setFechaActualizacion();
            //postResponseDto.setFechaCreacion(post.get);
            postResponseDto.setUsuario(usuarioResponseDto);
            postResponseDtoList.add(postResponseDto);
        }
        response.setContenido(postResponseDtoList);

        return response;

    }


    @Operation(
            summary = "Crear un nuevo post",
            description = "Crea un nuevo post con los parametros indicados"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Post encontrados",
                    content = @Content(schema = @Schema(implementation = PostResponseDto.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Post no formado correctamente",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            )
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PostResponseDto guardarPost(@Valid @RequestBody PostRequestDto postRequestDto,
                                       Authentication authentication) {
        String email = authentication.getName();
        Post post = crearPostUseCase.createPost(postRequestDto,email);

        UsuarioResponseDto usuarioResponseDto = new UsuarioResponseDto();
        usuarioResponseDto.setNombre(post.getUsuario().getNombre());
        usuarioResponseDto.setId(post.getUsuario().getId());

        Set<String> nombreCategorias = new HashSet<>();
        for (Categoria categoria : post.getCategorias()) {
            nombreCategorias.add(categoria.getNombre());
        }

        PostResponseDto postResponseDto = new PostResponseDto();
        postResponseDto.setId(post.getId());
        postResponseDto.setTitulo(post.getTitulo());
        postResponseDto.setNombreCategorias(nombreCategorias);
        //postResponseDto.setFechaActualizacion();
        //postResponseDto.setFechaCreacion(post.get);
        postResponseDto.setUsuario(usuarioResponseDto);
        return postResponseDto;
    }


    @Operation(
            summary = "Obtener un post por ID",
            description = "Devuelve un post existente junto con su usuario y categorías."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Post encontrado",
                    content = @Content(schema = @Schema(implementation = PostResponseDto.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Post no encontrado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            )
    })
    @GetMapping(path = "/{id}")
    public PostResponseDto obtenerPostPorID(@PathVariable("id") Long id){
        Post post = obtenerPostsUseCase.obtenerPostPorID(id);
        PostResponseDto postResponseDto = new PostResponseDto();
        postResponseDto.setId(post.getId());
        postResponseDto.setTitulo(post.getTitulo());
        postResponseDto.setDescripcion(post.getDescripcion());

        UsuarioResponseDto usuarioResponseDto = new UsuarioResponseDto();
        usuarioResponseDto.setId(post.getUsuario().getId());
        usuarioResponseDto.setNombre(post.getUsuario().getNombre());

        postResponseDto.setUsuario(usuarioResponseDto);
        Set<Categoria> categorias = post.getCategorias();
        Set<String> categoriasNombre = new HashSet<>();
        for (Categoria categoria : categorias) {
            categoriasNombre.add(categoria.getNombre());
        }
        postResponseDto.setNombreCategorias(categoriasNombre);

        return postResponseDto;
    }

    @Operation(
            summary = "Eliminar un post por ID",
            description = "Elimina un post indicando el ID"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "204",
                    description = "Post eliminado correctamente"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Post no encontrado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            )
    })
    @DeleteMapping(path = "/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarPost(@PathVariable("id") Long id, Authentication authentication) {
        String email = authentication.getName();
        this.eliminarPostUseCase.eliminarPost(id,email);
    }

    @Operation(
            summary = "Editar post",
            description = "Editar un post indicando el ID"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Post Editado correctamente",
                    content = @Content(schema = @Schema(implementation = PostResponseDto.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Post no encontrado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "No autorizado para editar el Post",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            )
    })
    @PutMapping(path = "/{id}")
    @ResponseStatus(HttpStatus.OK)
    public PostResponseDto actualizarPost( @PathVariable("id") Long id, @Valid @RequestBody PostRequestDto postRequestDto, Authentication authentication) {
        String email = authentication.getName();
        Post post = actualizarPostUseCase.actualizarPost(postRequestDto,id,email);
        PostResponseDto postResponseDto = new PostResponseDto();
        postResponseDto.setId(post.getId());
        postResponseDto.setTitulo(post.getTitulo());
        postResponseDto.setDescripcion(post.getDescripcion());

        UsuarioResponseDto usuarioResponseDto = new UsuarioResponseDto();
        usuarioResponseDto.setId(post.getUsuario().getId());
        usuarioResponseDto.setNombre(post.getUsuario().getNombre());

        postResponseDto.setUsuario(usuarioResponseDto);
        Set<Categoria> categorias = post.getCategorias();
        Set<String> categoriasNombre = new HashSet<>();
        for (Categoria categoria : categorias) {
            categoriasNombre.add(categoria.getNombre());
        }
        postResponseDto.setNombreCategorias(categoriasNombre);
        return postResponseDto;
    }

    @Operation(
            summary = "Crear comentario",
            description = "Crear un comentario indicando el ID del post"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Comentario creado correctamente",
                    content = @Content(schema = @Schema(implementation = ComentarioResponseDto.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Post no encontrado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            ),
    })
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping(path = "/{id}/comentarios")
    public ComentarioResponseDto guardarComentario(@PathVariable("id")  Long id, @Valid @RequestBody ComentarioRequestDto comentarioRequestDto,
                                                   Authentication authentication) {
        String email = authentication.getName();
        Comentario comentario = this.crearComentarioUseCase.crearComentario(id,comentarioRequestDto,email);
        ComentarioResponseDto comentarioResponseDto = new ComentarioResponseDto();
        comentarioResponseDto.setId( comentario.getId());
        comentarioResponseDto.setComentario(comentario.getComentario());
        return comentarioResponseDto;
    }

    @Operation(
            summary = "Obtener comentarios",
            description = "Obtener lista de comentarios del post indicando el ID"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de comentarios del post",
                    content = @Content(schema = @Schema(implementation = ComentarioResponseDto.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Post no encontrado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            ),
    })
    @GetMapping(path = "/{id}/comentarios")
    public List<ComentarioResponseDto> obtenerComentarios(@PathVariable("id")  Long id){
        List<Comentario> comentarios = this.obtenerComentariosUseCase.obtenerComentarios(id);

        List<ComentarioResponseDto> comentarioResponseDtos = new ArrayList<>();
        for (Comentario comentario : comentarios) {
            ComentarioResponseDto comentarioResponseDto = new ComentarioResponseDto();
            comentarioResponseDto.setId(comentario.getId());
            comentarioResponseDto.setComentario(comentario.getComentario());

            comentarioResponseDtos.add(comentarioResponseDto);
        }
        return comentarioResponseDtos;
    }
}
