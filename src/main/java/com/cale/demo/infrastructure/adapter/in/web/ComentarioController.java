package com.cale.demo.infrastructure.adapter.in.web;

import com.cale.demo.application.port.in.comentario.ActualizarComentarioUseCase;
import com.cale.demo.application.port.in.comentario.EliminarComentarioUseCase;
import com.cale.demo.domain.Comentario;
import com.cale.demo.infrastructure.adapter.in.web.dto.request.ComentarioRequestDto;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.ComentarioResponseDto;
import com.cale.demo.excepciones.ErrorResponse;
import com.cale.demo.services.ComentarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/comentarios")
@Tag(
        name = "Comentarios",
        description = "Endpoints para editar o eliminar comentarios."
)
@SecurityRequirement(name = "bearerAuth")
public class ComentarioController {

    final EliminarComentarioUseCase eliminarComentarioUseCase;
    final ActualizarComentarioUseCase actualizarComentarioUseCase;

    public ComentarioController(EliminarComentarioUseCase eliminarComentarioUseCase, ActualizarComentarioUseCase actualizarComentarioUseCase) {
        this.eliminarComentarioUseCase = eliminarComentarioUseCase;
        this.actualizarComentarioUseCase = actualizarComentarioUseCase;
    }


    @Autowired
    private ComentarioService comentarioService;

    @Operation(
            summary = "Eliminar comentario",
            description = "Elimina comentario indicado"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "204",
                    description = "Comentario eliminado"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Comentario no encontrado.",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            )
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarComentario(@PathVariable long id, Authentication authentication) {
        String email = authentication.getName();
        this.eliminarComentarioUseCase.eliminarComentario(id,email);
    }

    @Operation(
            summary = "Editar comentario",
            description = "Edita el comentario con parametros indicados"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Comentario editado correctamente",
                    content = @Content(schema = @Schema(implementation = ComentarioResponseDto.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Comentario no encontrado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            )
    })
    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ComentarioResponseDto editarComentario(@PathVariable long id, @Valid @RequestBody ComentarioRequestDto comentarioRequestDto, Authentication authentication) {
        String email = authentication.getName();
        Comentario comentario = this.actualizarComentarioUseCase.editarComentario(id,comentarioRequestDto.getComentario(),email);

        ComentarioResponseDto comentarioResponseDto = new ComentarioResponseDto();
        comentarioResponseDto.setId(comentario.getId());
        comentarioResponseDto.setComentario(comentario.getComentario());
        return comentarioResponseDto;
    }
}
