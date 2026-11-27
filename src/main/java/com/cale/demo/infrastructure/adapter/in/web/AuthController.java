package com.cale.demo.infrastructure.adapter.in.web;

import com.cale.demo.application.port.in.auth.LoginCommand;
import com.cale.demo.application.port.in.auth.LoginUseCase;
import com.cale.demo.application.port.in.auth.RegistrarUsuarioCommand;
import com.cale.demo.application.port.in.auth.RegistrarUsuarioUseCase;
import com.cale.demo.domain.Usuario;
import com.cale.demo.infrastructure.adapter.in.web.dto.request.LoginRequest;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.LoginResponse;
import com.cale.demo.infrastructure.adapter.in.web.dto.request.RegisterRequest;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.UsuarioResponseDto;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.ErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@Tag(
        name = "Autenticación",
        description = "Endpoints para registro y autenticación de usuarios."
)
public class AuthController {

    private final RegistrarUsuarioUseCase registrarUsuarioUseCase;
    private final LoginUseCase loginUseCase;

    public AuthController(RegistrarUsuarioUseCase registrarUsuarioUseCase, LoginUseCase loginUseCase) {
        this.registrarUsuarioUseCase = registrarUsuarioUseCase;
        this.loginUseCase = loginUseCase;
    }

    @Operation(
            summary = "Registrar un usuario",
            description = "Crea un nuevo usuario en el sistema con rol USER."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Usuario registrado correctamente",
                    content = @Content(schema = @Schema(implementation = Usuario.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Datos inválidos",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "El email ya está registrado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            )
    })
    @PostMapping("/register")
    public UsuarioResponseDto register(@Valid @RequestBody RegisterRequest registerRequest) {
        RegistrarUsuarioCommand command = new RegistrarUsuarioCommand(
                registerRequest.getNombre(),
                registerRequest.getApellido(),
                registerRequest.getEmail(),
                registerRequest.getPassword()
        );

        Usuario usuario = registrarUsuarioUseCase.register(command);

        UsuarioResponseDto responseDto = new UsuarioResponseDto();
        responseDto.setNombre(usuario.getNombre());
        responseDto.setId(usuario.getId());

        return responseDto;
    }

    @Operation(
            summary = "Iniciar sesión",
            description = "Autentica un usuario y devuelve un token JWT."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Login exitoso",
                    content = @Content(
                            schema = @Schema(implementation = LoginResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Datos inválidos",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Credenciales incorrectas",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            )
    })
    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest loginRequest) {

        LoginCommand command = new LoginCommand(
                loginRequest.getEmail(),
                loginRequest.getPassword()
        );

        LoginResponse loginResponse = new LoginResponse();
        loginResponse.setToken(loginUseCase.login(command));

        return loginResponse;
    }
}
