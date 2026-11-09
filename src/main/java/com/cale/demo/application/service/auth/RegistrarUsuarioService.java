package com.cale.demo.application.service.auth;

import com.cale.demo.application.port.in.auth.RegistrarUsuarioUseCase;
import com.cale.demo.application.port.out.auth.PasswordEncoderPort;
import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.domain.Usuario;
import com.cale.demo.excepciones.RecursoYaExisteException;
import com.cale.demo.infrastructure.adapter.in.web.dto.request.RegisterRequest;
import org.springframework.stereotype.Service;

@Service
public class RegistrarUsuarioService implements RegistrarUsuarioUseCase {

    final UsuarioRepositoryPort usuarioRepositoryPort;
    final PasswordEncoderPort passwordEncoder;

    public RegistrarUsuarioService( UsuarioRepositoryPort usuarioRepositoryPort, PasswordEncoderPort passwordEncoder) {
        this.usuarioRepositoryPort = usuarioRepositoryPort;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public Usuario register(RegisterRequest registerRequest) {
        String email = registerRequest.getEmail();
        if (this.usuarioRepositoryPort.obtenerUsuarioPorMail(email) != null) {
            throw new RecursoYaExisteException("El usuario existe en el sistema");
        }
        String passwordEncoded = this.passwordEncoder.encode(registerRequest.getPassword());
        registerRequest.setPassword(passwordEncoded);
        return this.usuarioRepositoryPort.guardar(registerRequest);

    }
}
