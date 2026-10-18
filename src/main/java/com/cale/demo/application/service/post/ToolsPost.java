package com.cale.demo.application.service.post;

import com.cale.demo.domain.Categoria;
import com.cale.demo.domain.Post;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.PostResponseDto;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.UsuarioResponseDto;

import java.util.stream.Collectors;

public class ToolsPost {

    public PostResponseDto convertirPostADto(Post post) {
        UsuarioResponseDto usuarioResponseDto = new UsuarioResponseDto();
        PostResponseDto postResponseDto = new PostResponseDto();
        postResponseDto.setId(post.getId());
        postResponseDto.setTitulo(post.getTitulo());
        postResponseDto.setDescripcion(post.getDescripcion());
        usuarioResponseDto.setNombre(post.getUsuario().getNombre());
        usuarioResponseDto.setId(post.getUsuario().getId());
        postResponseDto.setUsuario(usuarioResponseDto);
        //postResponseDto.setFechaCreacion(post.getFechaCreacion());
        //postResponseDto.setFechaActualizacion(post.getFechaModificacion());
        postResponseDto.setNombreCategorias(
                post.getCategorias()
                        .stream()
                        .map(Categoria::getNombre)
                        .collect(Collectors.toSet())
        );

        return postResponseDto;
    }
}
