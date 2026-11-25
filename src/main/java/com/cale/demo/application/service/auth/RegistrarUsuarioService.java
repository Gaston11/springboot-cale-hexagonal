package com.cale.demo.application.service.auth;

import com.cale.demo.application.port.in.auth.RegistrarUsuarioCommand;
import com.cale.demo.application.port.in.auth.RegistrarUsuarioUseCase;
import com.cale.demo.application.port.out.auth.PasswordEncoderPort;
import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.domain.Rol;
import com.cale.demo.domain.Usuario;
import com.cale.demo.application.excepciones.RecursoYaExisteException;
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
    public Usuario register(RegistrarUsuarioCommand registrarUsuarioCommand) {
        String email = registrarUsuarioCommand.getEmail();
        if (this.usuarioRepositoryPort.obtenerUsuarioPorMail(email).isPresent()) {
            throw new RecursoYaExisteException("El usuario existe en el sistema");
        }
        String passwordEncoded = this.passwordEncoder.encode(registrarUsuarioCommand.getPassword());

        Usuario usuario = new Usuario(
                null,
                registrarUsuarioCommand.getNombre(),
                registrarUsuarioCommand.getEmail(),
                10,
                registrarUsuarioCommand.getApellido()
        );

        usuario.setPassword(passwordEncoded);
        usuario.setRol(Rol.USER);
        return this.usuarioRepositoryPort.guardar(usuario);
    }
}
