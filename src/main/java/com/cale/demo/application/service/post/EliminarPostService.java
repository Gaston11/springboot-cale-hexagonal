package com.cale.demo.application.service.post;

import com.cale.demo.application.port.in.post.EliminarPostUseCase;
import com.cale.demo.application.port.out.post.PostRepositoryPort;
import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.domain.Post;
import com.cale.demo.domain.Rol;
import com.cale.demo.domain.Usuario;
import com.cale.demo.exepciones.NoAutorizadoException;

public class EliminarPostService implements EliminarPostUseCase {

    private PostRepositoryPort postRepositoryPort;
    private UsuarioRepositoryPort usuarioRepositoryPort;

    public EliminarPostService(PostRepositoryPort postRepositoryPort, UsuarioRepositoryPort usuarioRepositoryPort) {
        this.postRepositoryPort = postRepositoryPort;
        this.usuarioRepositoryPort = usuarioRepositoryPort;
    }


    @Override
    public void eliminarPost(Long id, String email) {
        Usuario usuario = this.usuarioRepositoryPort.obtenerUsuarioPorMail(email);
        Post post = this.postRepositoryPort.findPostById(id);
        if (!post.getUsuario().getId().equals(usuario.getId()) &&
            usuario.getRol() != Rol.ADMIN) {
            throw new NoAutorizadoException("No autorizado, no puedes eliminar el post");
        }
        this.postRepositoryPort.eliminarPost(id);
    }
}
