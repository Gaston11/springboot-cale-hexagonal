package com.cale.demo.services;

import com.cale.demo.exepciones.RecursoNoEncontradoException;
import com.cale.demo.domain.Usuario;
import com.cale.demo.repositories.UsuarioRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class CurrentUserService {

    private final UsuarioRepository usuarioRepository;

    public CurrentUserService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public Usuario getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();

        return this.usuarioRepository.findByEmail(email).orElseThrow(
                () -> new RecursoNoEncontradoException("Usuario no encontrado")
        );
    }
}
