package com.cale.demo.infrastructure.adapter.in.web.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Prioridad para cambiar a usuario")
public class PrioridadRequest {

    @Schema(
            description = "Prioridad del usuario",
            example = "10"
    )

    @NotNull
    @Min(1)
    private Integer prioridad;

    public Integer getPrioridad() {
        return prioridad;
    }

    public void setPrioridad(Integer prioridad) {
        this.prioridad = prioridad;
    }
}
