package com.cale.demo.application.service.auth;


import com.cale.demo.application.port.in.auth.LoginUseCase;
import com.cale.demo.application.port.out.auth.PasswordEncoderPort;
import com.cale.demo.application.port.out.auth.TokenGeneratorPort;
import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.domain.Usuario;
import com.cale.demo.excepciones.NoAutorizadoException;
import com.cale.demo.infrastructure.adapter.in.web.dto.request.LoginRequest;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class LoginService implements LoginUseCase {

    final UsuarioRepositoryPort usuarioRepositoryPort;
    final PasswordEncoderPort passwordEncoderPort;
    final TokenGeneratorPort tokenGeneratorPort;

    public LoginService(UsuarioRepositoryPort usuarioRepositoryPort, PasswordEncoderPort passwordEncoderPort,
                        TokenGeneratorPort tokenGeneratorPort) {
        this.usuarioRepositoryPort = usuarioRepositoryPort;
        this.passwordEncoderPort = passwordEncoderPort;
        this.tokenGeneratorPort = tokenGeneratorPort;
    }


    @Override
    public String login(LoginRequest loginRequest) {
        String email = loginRequest.getEmail();
        Optional<Usuario> usuario = this.usuarioRepositoryPort.obtenerUsuarioPorMail(email);

        if (!passwordEncoderPort.matches(
                loginRequest.getPassword(), usuario.get().getPassword())) {
            throw new NoAutorizadoException("Credenciales incorrectas");
        }
        return this.tokenGeneratorPort.generateToken(email);
    }
}
