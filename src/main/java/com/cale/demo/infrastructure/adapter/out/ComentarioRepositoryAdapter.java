package com.cale.demo.infrastructure.adapter.out;

import com.cale.demo.application.port.out.comentario.ComentarioRepositoryPort;
import com.cale.demo.domain.Usuario;
import com.cale.demo.exepciones.RecursoNoEncontradoException;
import com.cale.demo.infrastructure.adapter.in.web.dto.request.ComentarioRequestDto;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.ComentarioResponseDto;
import com.cale.demo.infrastructure.persistence.entity.comentario.ComentarioJPAEntity;
import com.cale.demo.infrastructure.persistence.entity.comentario.SpringDataComentarioRepository;
import com.cale.demo.infrastructure.persistence.entity.post.PostJPAEntity;
import com.cale.demo.infrastructure.persistence.entity.post.SpringDataPostRepository;
import com.cale.demo.infrastructure.persistence.entity.usuario.SpringDataUsuarioRepository;
import com.cale.demo.infrastructure.persistence.entity.usuario.UsuarioJPAEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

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
    public ComentarioResponseDto guardarComentario(Long id, ComentarioRequestDto comentarioRequestDto, Usuario usuario) {

        PostJPAEntity postJPAEntity = this.postRepositoryPort.getReferenceById(id);
        UsuarioJPAEntity usuarioJPAEntity = this.usuarioRepositoryPort.getReferenceById(usuario.getId());

        ComentarioJPAEntity comentarioJPAEntity = new ComentarioJPAEntity();
        comentarioJPAEntity.setComentario(comentarioRequestDto.getComentario());
        comentarioJPAEntity.setPost(postJPAEntity);
        comentarioJPAEntity.setUsuario(usuarioJPAEntity);

        comentarioJPAEntity = this.comentarioRepositoryPort.save(comentarioJPAEntity);
        ComentarioResponseDto comentarioResponseDto = new ComentarioResponseDto();
        comentarioResponseDto.setComentario(comentarioJPAEntity.getComentario());
        return comentarioResponseDto;
    }

    @Override
    public List<ComentarioResponseDto> obtenerComentarios(Long id) {

        if (!this.comentarioRepositoryPort.existsById(id)) {
            throw new RecursoNoEncontradoException("No existe post con el id: " + id);
        }

        List<ComentarioJPAEntity> comentarioJPAEntityList = this.comentarioRepositoryPort.findByPostId(id);
        List<ComentarioResponseDto> comentarioResponseDtoList = new ArrayList<>();

        for (ComentarioJPAEntity comentario: comentarioJPAEntityList){
            ComentarioResponseDto comentarioResponseDto = new ComentarioResponseDto();
            comentarioResponseDto.setComentario(comentario.getComentario());
            comentarioResponseDto.setId(comentario.getId());
            comentarioResponseDto.setFechaActualizacion(comentario.getFechaModificacion());
            comentarioResponseDto.setFechaCreacion(comentario.getFechaCreacion());
            comentarioResponseDtoList.add(comentarioResponseDto);
        }

        return comentarioResponseDtoList;
    }
}
