package com.cale.demo.infrastructure.adapter.in.web.mapper;

import com.cale.demo.application.port.in.post.ActualizarPostCommand;
import com.cale.demo.application.port.in.post.CrearComentarioCommand;
import com.cale.demo.application.port.in.post.CrearPostCommand;
import com.cale.demo.domain.Categoria;
import com.cale.demo.domain.Post;
import com.cale.demo.infrastructure.adapter.in.web.dto.request.ComentarioRequestDto;
import com.cale.demo.infrastructure.adapter.in.web.dto.request.PostRequestDto;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.PostResponseDto;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.UsuarioResponseDto;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class PostWebMapper {

    public CrearPostCommand toCommand(PostRequestDto dto) {
        return new CrearPostCommand(
                dto.getTitulo(),
                dto.getDescripcion(),
                dto.getCategoriaIds()
        );
    }

    public PostResponseDto toResponse(Post post) {

        UsuarioResponseDto usuarioDto = new UsuarioResponseDto();
        usuarioDto.setId(post.getUsuario().getId());
        usuarioDto.setNombre(post.getUsuario().getNombre());

        PostResponseDto response = new PostResponseDto();
        response.setId(post.getId());
        response.setTitulo(post.getTitulo());
        response.setDescripcion(post.getDescripcion());
        response.setUsuario(usuarioDto);

        response.setNombreCategorias(
                post.getCategorias()
                        .stream()
                        .map(Categoria::getNombre)
                        .collect(Collectors.toSet())
        );

        return response;
    }

    public ActualizarPostCommand toActualizarCommand(PostRequestDto dto) {
        return new ActualizarPostCommand(
                dto.getTitulo(),
                dto.getDescripcion(),
                dto.getCategoriaIds()
        );
    }

    public CrearComentarioCommand toCrearComentarioCommand(
            ComentarioRequestDto dto) {

        return new CrearComentarioCommand(
                dto.getComentario()
        );
    }
}