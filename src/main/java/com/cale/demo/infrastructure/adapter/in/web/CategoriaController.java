package com.cale.demo.infrastructure.adapter.in.web;

import com.cale.demo.application.port.in.categoria.CrearCategoriaUseCase;
import com.cale.demo.application.port.in.categoria.EliminarCategoriaUseCase;
import com.cale.demo.application.port.in.categoria.ObtenerCategoriaUseCase;
import com.cale.demo.application.port.in.categoria.ObtenerCategoriasUseCase;
import com.cale.demo.domain.Categoria;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.ErrorResponse;
import com.cale.demo.infrastructure.adapter.in.web.dto.request.CategoriaRequestDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/categoria")
@Tag(
        name = "Categoria",
        description = "Endpoints para registro de categorias."
)
@SecurityRequirement(name = "bearerAuth")
public class CategoriaController {

    private final CrearCategoriaUseCase crearCategoriaUseCase;
    private final EliminarCategoriaUseCase eliminarCategoriaUseCase;
    private final ObtenerCategoriaUseCase obtenerCategoriaUseCase;
    private final ObtenerCategoriasUseCase obtenerCategoriasUseCase;

    public CategoriaController(CrearCategoriaUseCase crearCategoriaUseCase, EliminarCategoriaUseCase eliminarCategoriaUseCase,
                               ObtenerCategoriaUseCase obtenerCategoriaUseCase,  ObtenerCategoriasUseCase obtenerCategoriasUseCase) {
        this.eliminarCategoriaUseCase = eliminarCategoriaUseCase;
        this.crearCategoriaUseCase = crearCategoriaUseCase;
        this.obtenerCategoriaUseCase = obtenerCategoriaUseCase;
        this.obtenerCategoriasUseCase = obtenerCategoriasUseCase;
    }

    @Operation(
            summary = "Obtiene todas las categorias",
            description = "Obtiene todas las categorias"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Categorias encontradas",
                    content = @Content(schema = @Schema(implementation = Categoria.class))
            ),
    })
    @GetMapping
    public List<Categoria> obetenerCategorias(){
        return this.obtenerCategoriasUseCase.obtenerCategorias();
    }

    @Operation(
            summary = "Guardar nueva categoria",
            description = "Crea una nueva categoria con los parametros indicados"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Categoria creada",
                    content = @Content(schema = @Schema(implementation = Categoria.class))
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Error al crear Categoria.",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            )
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Categoria guardarCategoria(
            @Valid @RequestBody CategoriaRequestDto categoriaRequestDto,
            Authentication authentication) {

        String email = authentication.getName();

        return crearCategoriaUseCase.create(
                categoriaRequestDto.getNombre(),
                email
        );
    }

    @Operation(
            summary = "Obtener categoria por ID",
            description = "Encuentra categoria por ID"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Categoria encontrada",
                    content = @Content(schema = @Schema(implementation = Categoria.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Categoria no encontrada",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            )
    })
    @GetMapping(path = "/{id}")
    public Categoria obtenerCategoriaPorID(@PathVariable("id") Long id){
        return obtenerCategoriaUseCase.obtenerCategoriaPorID(id);
    }

    @Operation(
            summary = "Eliminar categoria",
            description = "Elimina categoria por ID"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "204",
                    description = "Categoria eliminada"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Categoria no encontrada",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            )
    })
    @DeleteMapping(path = "/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarCategoria(@PathVariable("id") Long id, Authentication authentication){
        String email = authentication.getName();
        eliminarCategoriaUseCase.eliminarCategoria(id, email);
    }



}
