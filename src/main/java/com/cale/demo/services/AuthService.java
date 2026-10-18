package com.cale.demo.services;

import com.cale.demo.domain.Usuario;
import com.cale.demo.infrastructure.adapter.in.web.dto.request.LoginRequest;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.LoginResponse;
import com.cale.demo.infrastructure.adapter.in.web.dto.request.RegisterRequest;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.UsuarioResponseDto;
import com.cale.demo.exepciones.CredencialesInvalidasException;
import com.cale.demo.exepciones.RecursoYaExisteException;
import com.cale.demo.domain.Rol;
import com.cale.demo.repositories.UsuarioRepository;
import com.cale.demo.security.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    /*

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    @Value("${app.prioridad.maximo:10}")
    private int prioridadMaximo;

    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public UsuarioResponseDto register(RegisterRequest registerRequest) {
        Usuario usuario = new Usuario();
        String email = registerRequest.getEmail();
        if(this.esEmailRepetido(email)){
            throw new RecursoYaExisteException("El email ya existe");
        }
        usuario.setNombre(registerRequest.getNombre());
        usuario.setApellido(registerRequest.getApellido());
        usuario.setEmail(email);
        usuario.setPrioridad(prioridadMaximo);

        String passwordHash = this.passwordEncoder.encode(registerRequest.getPassword());
        usuario.setPassword(passwordHash);

        usuario.setRol(Rol.USER);

        return convertirUsuarioADto(usuarioRepository.save(usuario));
    }

    private UsuarioResponseDto convertirUsuarioADto(Usuario usuario) {
        UsuarioResponseDto usuarioResponseDto = new UsuarioResponseDto();
        usuarioResponseDto.setId(usuario.getId());
        usuarioResponseDto.setNombre(usuario.getNombre());
        usuarioResponseDto.setFechaCreacion(usuario.getFechaCreacion());
        usuarioResponseDto.setFechaActualizacion(usuario.getFechaModificacion());
        return usuarioResponseDto;
    }

    public LoginResponse login(LoginRequest loginRequest){
        Usuario usuario = usuarioRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> new CredencialesInvalidasException("Credenciales inválidas"));

        if(!passwordEncoder.matches(loginRequest.getPassword(), usuario.getPassword())){
            throw new CredencialesInvalidasException("Credenciales inválidas");
        }
        LoginResponse loginResponse = new LoginResponse();
        loginResponse.setToken(jwtService.generarToken(usuario.getEmail()));

        return loginResponse;
    }

    private boolean esEmailRepetido(String email){
        return usuarioRepository.findByEmail(email).isPresent();
    }


     */
}
