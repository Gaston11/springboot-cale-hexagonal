package com.cale.demo.application.service.auth;

import com.cale.demo.application.port.in.auth.LoginCommand;
import com.cale.demo.application.port.in.auth.RegistrarUsuarioCommand;
import com.cale.demo.application.port.out.auth.PasswordEncoderPort;
import com.cale.demo.application.port.out.auth.TokenGeneratorPort;
import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.domain.Usuario;
import com.cale.demo.application.excepciones.CredencialesInvalidasException;
import com.cale.demo.application.excepciones.RecursoYaExisteException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

public class AuthServiceTest {

    @Test
    public void registrarUsuarioValido() {
        UsuarioRepositoryPort usuarioRepositoryPort = Mockito.mock(UsuarioRepositoryPort.class);
        PasswordEncoderPort passwordEncoder = Mockito.mock(PasswordEncoderPort.class);

        RegistrarUsuarioService registrarUsuarioService = new RegistrarUsuarioService(usuarioRepositoryPort,
                passwordEncoder);

        RegistrarUsuarioCommand registrarUsuarioCommand = new RegistrarUsuarioCommand("nombre",
                "apellido","email@mail.com","password");

        Usuario usuario = new Usuario(1L,"nombre","email@mail.com",10,"apellido");

        when(usuarioRepositoryPort.obtenerUsuarioPorMail("email@mail.com")).thenReturn(Optional.empty());
        when(usuarioRepositoryPort.guardar(any(Usuario.class))).thenReturn(usuario);
        when(passwordEncoder.encode(registrarUsuarioCommand.getPassword())).thenReturn("password_encriptado");

        Usuario usuarioActual = registrarUsuarioService.register(registrarUsuarioCommand);

        Assertions.assertNotNull(usuarioActual);
        Assertions.assertEquals(1L, usuarioActual.getId());
        Assertions.assertEquals("nombre", usuarioActual.getNombre());
        Assertions.assertEquals("apellido", usuarioActual.getApellido());
        Assertions.assertEquals(10,usuarioActual.getPrioridad());
        verify(passwordEncoder).encode("password");
        verify(usuarioRepositoryPort).guardar(any(Usuario.class));

    }

    @Test
    public void registerDebeFallarSiEmailYaExiste() {
        UsuarioRepositoryPort usuarioRepositoryPort = Mockito.mock(UsuarioRepositoryPort.class);
        PasswordEncoderPort passwordEncoder = Mockito.mock(PasswordEncoderPort.class);

        RegistrarUsuarioService registrarUsuarioService = new RegistrarUsuarioService(usuarioRepositoryPort,
                passwordEncoder);

        RegistrarUsuarioCommand registrarUsuarioCommand = new RegistrarUsuarioCommand("nombre",
                "apellido","email@mail.com","pasword");

        Usuario usuario = new Usuario(1L,"nombre","email@mail.com",10,"apellido");

        when(usuarioRepositoryPort.obtenerUsuarioPorMail(registrarUsuarioCommand.getEmail())).thenReturn(Optional.of(usuario));

        Assertions.assertThrows(RecursoYaExisteException.class, () -> registrarUsuarioService.register(registrarUsuarioCommand));

    }

    @Test
    public void loginDebeDevolverJWTCuandoLasCredencialesSonCorrectas(){
        UsuarioRepositoryPort usuarioRepositoryPort = Mockito.mock(UsuarioRepositoryPort.class);
        PasswordEncoderPort passwordEncoder = Mockito.mock(PasswordEncoderPort.class);
        TokenGeneratorPort tokenGeneratorPort = Mockito.mock(TokenGeneratorPort.class);

        LoginService loginService = new LoginService(usuarioRepositoryPort,passwordEncoder,tokenGeneratorPort);

        Usuario usuario = new Usuario(1L,"nombre","email@mail.com",10,"apellido");
        usuario.setPassword("password");

        LoginCommand loginCommand = new LoginCommand("email@mail.com","password");

        when(usuarioRepositoryPort.obtenerUsuarioPorMail(loginCommand.getEmail())).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("password", "password"))
                .thenReturn(true);
        when(tokenGeneratorPort.generateToken(loginCommand.getEmail())).thenReturn("token");

        String token = loginService.login(loginCommand);
        Assertions.assertEquals("token", token);
        verify(passwordEncoder).matches("password", "password");
        verify(tokenGeneratorPort).generateToken("email@mail.com");

    }

    @Test
    public void loginFallaCuandoLasCredencialesSonIncorrectas(){
        UsuarioRepositoryPort usuarioRepositoryPort = Mockito.mock(UsuarioRepositoryPort.class);
        PasswordEncoderPort passwordEncoder = Mockito.mock(PasswordEncoderPort.class);
        TokenGeneratorPort tokenGeneratorPort = Mockito.mock(TokenGeneratorPort.class);

        LoginService loginService = new LoginService(usuarioRepositoryPort,passwordEncoder,tokenGeneratorPort);

        Usuario usuario = new Usuario(1L,"nombre","email@mail.com",10,"apellido");
        usuario.setPassword("passwordHash");

        LoginCommand loginCommand =
                new LoginCommand("email@mail.com", "password");

        when(usuarioRepositoryPort.obtenerUsuarioPorMail(loginCommand.getEmail()))
                .thenReturn(Optional.of(usuario));

        when(passwordEncoder.matches("password", "passwordHash"))
                .thenReturn(false);

        Assertions.assertThrows(
                CredencialesInvalidasException.class,
                () -> loginService.login(loginCommand)
        );

        verify(tokenGeneratorPort, never()).generateToken(anyString());

    }

}
