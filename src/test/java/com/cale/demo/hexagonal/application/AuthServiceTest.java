package com.cale.demo.hexagonal.application;

import com.cale.demo.application.port.out.auth.PasswordEncoderPort;
import com.cale.demo.application.port.out.auth.TokenGeneratorPort;
import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.application.service.auth.LoginService;
import com.cale.demo.application.service.auth.RegistrarUsuarioService;
import com.cale.demo.domain.Usuario;
import com.cale.demo.excepciones.NoAutorizadoException;
import com.cale.demo.excepciones.RecursoYaExisteException;
import com.cale.demo.infrastructure.adapter.in.web.dto.request.LoginRequest;
import com.cale.demo.infrastructure.adapter.in.web.dto.request.RegisterRequest;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

public class AuthServiceTest {

    @Test
    public void registrarUsuarioValido() {
        UsuarioRepositoryPort usuarioRepositoryPort = Mockito.mock(UsuarioRepositoryPort.class);
        PasswordEncoderPort passwordEncoder = Mockito.mock(PasswordEncoderPort.class);

        RegistrarUsuarioService registrarUsuarioService = new RegistrarUsuarioService(usuarioRepositoryPort,
                passwordEncoder);

        RegisterRequest registerRequest = new RegisterRequest();
        registerRequest.setEmail("email@mail.com");
        registerRequest.setPassword("password");
        registerRequest.setNombre("nombre");
        registerRequest.setApellido("apellido");

        Usuario usuario = new Usuario(1L,"nombre","email@mail.com",10,"apellido");

        when(usuarioRepositoryPort.obtenerUsuarioPorMail("email@mail.com")).thenReturn(Optional.empty());
        when(usuarioRepositoryPort.guardar(any(Usuario.class))).thenReturn(usuario);
        when(passwordEncoder.encode(registerRequest.getPassword())).thenReturn("password_encriptado");

        Usuario usuarioActual = registrarUsuarioService.register(registerRequest);

        Assertions.assertNotNull(usuarioActual);
        Assertions.assertEquals(1L, usuarioActual.getId());
        Assertions.assertEquals("nombre", usuarioActual.getNombre());
        Assertions.assertEquals("apellido", usuarioActual.getApellido());
        Assertions.assertEquals(10,usuarioActual.getPrioridad());

    }

    @Test
    public void registerDebeFallarSiEmailYaExiste() {
        UsuarioRepositoryPort usuarioRepositoryPort = Mockito.mock(UsuarioRepositoryPort.class);
        PasswordEncoderPort passwordEncoder = Mockito.mock(PasswordEncoderPort.class);

        RegistrarUsuarioService registrarUsuarioService = new RegistrarUsuarioService(usuarioRepositoryPort,
                passwordEncoder);

        RegisterRequest registerRequest = new RegisterRequest();
        registerRequest.setEmail("email@mail.com");
        registerRequest.setPassword("password");
        registerRequest.setNombre("nombre");
        registerRequest.setApellido("apellido");

        Usuario usuario = new Usuario(1L,"nombre","email@mail.com",10,"apellido");

        when(usuarioRepositoryPort.obtenerUsuarioPorMail(registerRequest.getEmail())).thenReturn(Optional.of(usuario));

        Assertions.assertThrows(RecursoYaExisteException.class, () -> registrarUsuarioService.register(registerRequest));

    }

    @Test
    public void loginDebeDevolverJWTCuandoLasCredencialesSonCorrectas(){
        UsuarioRepositoryPort usuarioRepositoryPort = Mockito.mock(UsuarioRepositoryPort.class);
        PasswordEncoderPort passwordEncoder = Mockito.mock(PasswordEncoderPort.class);
        TokenGeneratorPort tokenGeneratorPort = Mockito.mock(TokenGeneratorPort.class);

        LoginService loginService = new LoginService(usuarioRepositoryPort,passwordEncoder,tokenGeneratorPort);

        Usuario usuario = new Usuario(1L,"nombre","email@mail.com",10,"apellido");
        usuario.setPassword("password");

        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setEmail("email@mail");
        loginRequest.setPassword("password");

        when(usuarioRepositoryPort.obtenerUsuarioPorMail(loginRequest.getEmail())).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches(anyString(),anyString())).thenReturn(true);
        when(tokenGeneratorPort.generateToken(loginRequest.getEmail())).thenReturn("token");

        String token = loginService.login(loginRequest);
        Assertions.assertEquals("token", token);

    }

    @Test
    public void loginFallaCuandoLasCredencialesSonIncorrectas(){
        UsuarioRepositoryPort usuarioRepositoryPort = Mockito.mock(UsuarioRepositoryPort.class);
        PasswordEncoderPort passwordEncoder = Mockito.mock(PasswordEncoderPort.class);
        TokenGeneratorPort tokenGeneratorPort = Mockito.mock(TokenGeneratorPort.class);

        LoginService loginService = new LoginService(usuarioRepositoryPort,passwordEncoder,tokenGeneratorPort);

        Usuario usuario = new Usuario(1L,"nombre","email@mail.com",10,"apellido");
        usuario.setPassword("password");

        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setEmail("email@mail");
        loginRequest.setPassword("password");

        when(usuarioRepositoryPort.obtenerUsuarioPorMail(loginRequest.getEmail())).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("password_incorrecta","passwordHash")).thenReturn(false);
        //when(tokenGeneratorPort.generateToken(loginRequest.getEmail())).thenReturn("token");

        Assertions.assertThrows(NoAutorizadoException.class, () -> loginService.login(loginRequest));

    }

}
