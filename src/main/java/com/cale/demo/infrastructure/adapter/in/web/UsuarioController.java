package com.cale.demo.infrastructure.adapter.in.web;

import com.cale.demo.application.pagination.PageQuery;
import com.cale.demo.application.pagination.PageResult;
import com.cale.demo.application.port.in.usuario.*;
import com.cale.demo.domain.Usuario;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.ErrorResponse;
import com.cale.demo.infrastructure.adapter.in.web.dto.request.PrioridadRequest;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.PageResponse;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.UsuarioResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/usuario")
@Tag(
        name = "Usuario",
        description = "Endpoints para Usuarios."
)
@SecurityRequirement(name = "bearerAuth")
public class UsuarioController {

    final ObtenerUsuariosUseCase obtenerUsuariosUseCase;
    final ObtenerUsuarioUseCase obtenerUsuarioUseCase;
    final ObtenerUsuarioPorPrioridadUseCase obtenerUsuarioPorPrioridadUseCase;
    final EliminarUsuarioUseCase eliminarUsuarioUseCase;
    final ActualizarPrioridadUseCase actualizarPrioridadUseCase;

    public UsuarioController(ObtenerUsuariosUseCase obtenerUsuariosUseCase, ObtenerUsuarioUseCase obtenerUsuarioUseCase,
                             ObtenerUsuarioPorPrioridadUseCase obtenerUsuarioPorPrioridadUseCase,
                             EliminarUsuarioUseCase eliminarUsuarioUseCase,
                             ActualizarPrioridadUseCase actualizarPrioridadUseCase) {
        this.obtenerUsuariosUseCase = obtenerUsuariosUseCase;
        this.obtenerUsuarioUseCase = obtenerUsuarioUseCase;
        this.obtenerUsuarioPorPrioridadUseCase = obtenerUsuarioPorPrioridadUseCase;
        this.eliminarUsuarioUseCase = eliminarUsuarioUseCase;
        this.actualizarPrioridadUseCase = actualizarPrioridadUseCase;

    }

    @Operation(
            summary = "Obtener usuarios",
            description = "Devuelve los usuarios por pagina."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Usuarios encontrados",
                    content = @Content(schema = @Schema(implementation = UsuarioResponseDto.class))
            ),
    })
    @GetMapping
    public PageResponse<UsuarioResponseDto> obtenerUsuarios(Pageable pageable) {

        PageQuery pageQuery = new PageQuery(
                pageable.getPageNumber(),
                pageable.getPageSize()
        );

        PageResult<Usuario> usuarios =
                obtenerUsuariosUseCase.obtenerUsuarios(pageQuery);

        List<UsuarioResponseDto> usuarioResponseDtos = new ArrayList<>();

        for (Usuario usuario : usuarios.getContent()) {
            UsuarioResponseDto usuarioResponseDto = new UsuarioResponseDto();
            usuarioResponseDto.setId(usuario.getId());
            usuarioResponseDto.setNombre(usuario.getNombre());

            usuarioResponseDtos.add(usuarioResponseDto);
        }

        return new PageResponse<>(
                usuarioResponseDtos,
                usuarios.getPage(),
                usuarios.getSize(),
                usuarios.getTotalElements(),
                usuarios.getTotalPages()
        );
    }

    @Operation(
            summary = "Obtener usuario por ID",
            description = "Devuelve el usuario encontrado"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Usuario encontrado",
                    content = @Content(schema = @Schema(implementation = UsuarioResponseDto.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Usuario no encontrado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            )
    })
    @GetMapping(path = "/{id}")
    public UsuarioResponseDto obtenerUsuarioPorId(@PathVariable("id") Long id){
        Usuario usuario = this.obtenerUsuarioUseCase.obtenerPorId(id);
        UsuarioResponseDto usuarioResponseDto = new UsuarioResponseDto();
        usuarioResponseDto.setId(usuario.getId());
        usuarioResponseDto.setNombre(usuario.getNombre());

        return usuarioResponseDto;
    }

    @Operation(
            summary = "Obtener usuarios por prioridad",
            description = "Devuelve los usuarios encontrados por prioridad."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Usuarios encontrados",
                    content = @Content(schema = @Schema(implementation = UsuarioResponseDto.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Usuarios no encontrados",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            )
    })

    @GetMapping(path = "/query")
    public List<UsuarioResponseDto> obtenerUsuarioPorPrioridad(@RequestParam("prioridad") Integer prioridad){
        List<Usuario> usuarios = this.obtenerUsuarioPorPrioridadUseCase.obtenerUsuariosPorPrioridad(prioridad);
        List<UsuarioResponseDto> usuarioResponseDtos = new ArrayList<>();
        for (Usuario usuario : usuarios){
            UsuarioResponseDto usuarioResponseDto = new UsuarioResponseDto();
            usuarioResponseDto.setId(usuario.getId());
            usuarioResponseDto.setNombre(usuario.getNombre());
            usuarioResponseDtos.add(usuarioResponseDto);
        }
        return usuarioResponseDtos;
    }

    @Operation(
            summary = "Eliminar usuario",
            description = "Elimina el usuario encontrado."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "204",
                    description = "Usuario eliminado correctamente"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Usuario no encontrado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            )
    })
    @DeleteMapping(path = "/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarUsuarioPorId(@PathVariable("id") Long id, Authentication authentication){
        String email = authentication.getName();
        this.eliminarUsuarioUseCase.eliminarUsuario(id,email);
    }

    @Operation(
            summary = "Actualizar prioridad de usuario",
            description = "Actualiza la prioridad del usuario por id."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "204",
                    description = "Usuario actualizado correctamente"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Usuario no encontrado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            )
    })

    @PatchMapping(path = "/{id}/prioridad")
    public UsuarioResponseDto updatePrioridadDeUsuarioPorId(
            @PathVariable("id") Long id,
            @Valid @RequestBody PrioridadRequest prioridad,
            Authentication authentication) {

        String email = authentication.getName();

        Usuario usuario = this.actualizarPrioridadUseCase.actualizarPrioridad(
                id,
                prioridad.getPrioridad(),
                email
        );

        UsuarioResponseDto responseDto = new UsuarioResponseDto();
        responseDto.setId(usuario.getId());
        responseDto.setNombre(usuario.getNombre());

        return responseDto;
    }
}
