package com.cale.demo.infrastructure.adapter.in.web.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Respuesta, es una sugerencia de descripción del título")
public class DescripcionResponse {

    @Schema(
            description = "Descripción genereda por la IA",
            example = "El rock es una expresión musical..."
    )
    private String descripcion;

    public DescripcionResponse(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }
    public void setDescripcion(String descripcion) {}
}
