package com.cale.demo.services;

import com.cale.demo.infrastructure.adapter.in.web.dto.request.ComentarioRequestDto;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.ComentarioResponseDto;
import com.cale.demo.exepciones.NoAutorizadoException;
import com.cale.demo.exepciones.RecursoNoEncontradoException;
import com.cale.demo.domain.Comentario;
import com.cale.demo.domain.Rol;
import com.cale.demo.domain.Usuario;
import com.cale.demo.repositories.ComentarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ComentarioService {

    /*
    @Autowired
    private final ComentarioRepository comentarioRepository;
    private final CurrentUserService currentUserService;

    public ComentarioService(ComentarioRepository comentarioRepository, CurrentUserService currentUserService) {
        this.comentarioRepository = comentarioRepository;
        this.currentUserService = currentUserService;
    }

    public ComentarioResponseDto editarComentario(long idComentario, ComentarioRequestDto  comentarioRequestDto) {
        Comentario comentario = new Comentario();
        comentario = obtenerComentarioModelPorID(idComentario);
        Usuario usuario = this.currentUserService.getCurrentUser();

        if ((!comentario.getUsuario().getId().equals(usuario.getId())) && (usuario.getRol() != Rol.ADMIN)) {
            throw new NoAutorizadoException("El usuario no tiene permiso para editar este comentario");
        }

        comentario.setComentario(comentarioRequestDto.getComentario());
        comentarioRepository.save(comentario);
        ComentarioResponseDto comentarioResponseDto = new ComentarioResponseDto();
        comentarioResponseDto.setComentario(comentario.getComentario());
        comentarioResponseDto.setId(comentario.getId());
        return comentarioResponseDto;
    }

    public void eliminarComentario(long id) {
        Comentario comentario = this.obtenerComentarioModelPorID(id);
        Usuario usuario = this.currentUserService.getCurrentUser();

        if ((!comentario.getUsuario().getId().equals(usuario.getId())) && (usuario.getRol() != Rol.ADMIN)) {
            throw new NoAutorizadoException("El usuario no tiene permiso para editar este comentario");
        }
        comentarioRepository.deleteById(id);
    }

    private Comentario obtenerComentarioModelPorID(Long id) {
        return this.comentarioRepository.findById(id).
                orElseThrow(() -> new RecursoNoEncontradoException("Comentario no encontrado con ID: " + id));
    }

     */
}
