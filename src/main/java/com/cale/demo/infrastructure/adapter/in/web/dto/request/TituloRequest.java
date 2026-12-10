package com.cale.demo.infrastructure.adapter.in.web.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Titulo para que sea usado por la IA, para generar una descripción")
public class TituloRequest {

    @Schema(
            description = "Titulo para generar una descripción",
            example = "Genero musical Rock"
    )
    @NotBlank
    @Size(min = 5, max = 100, message = "El titulo debe tener entre 5 y 100 caracteres")
    private String titulo;

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }
}
