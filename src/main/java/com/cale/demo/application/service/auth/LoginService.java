package com.cale.demo.application.service.auth;


import com.cale.demo.application.port.in.auth.LoginCommand;
import com.cale.demo.application.port.in.auth.LoginUseCase;
import com.cale.demo.application.port.out.auth.PasswordEncoderPort;
import com.cale.demo.application.port.out.auth.TokenGeneratorPort;
import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.domain.Usuario;
import com.cale.demo.application.excepciones.CredencialesInvalidasException;
import org.springframework.stereotype.Service;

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
    public String login(LoginCommand loginCommand) {
        String email = loginCommand.getEmail();
        Usuario usuario = this.usuarioRepositoryPort
                .obtenerUsuarioPorMail(email)
                .orElseThrow(() ->
                        new CredencialesInvalidasException("Credenciales incorrectas"));

        if (!passwordEncoderPort.matches(
                loginCommand.getPassword(), usuario.getPassword())) {
            throw new CredencialesInvalidasException("Credenciales incorrectas");
        }
        return this.tokenGeneratorPort.generateToken(email);
    }
}
