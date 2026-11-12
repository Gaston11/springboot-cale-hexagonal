package com.cale.demo.infrastructure.adapter.in.web.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Datos necesarios para crear una nueva categoria")
public class CategoriaRequestDto {

    @Schema(
            description = "Nombre de la categoria",
            example = "Lenguajes"
    )
    @NotBlank
    private String nombre;

    public CategoriaRequestDto() {
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
}