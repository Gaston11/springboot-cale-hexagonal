package com.cale.demo.application.service.post;

import com.cale.demo.application.excepciones.OperacionInvalidaException;
import com.cale.demo.application.port.in.post.GenerarDescripcionUseCase;
import com.cale.demo.application.port.out.ia.GeneradorIAPort;
import org.springframework.stereotype.Service;

@Service
public class GenerarDescripcionService implements GenerarDescripcionUseCase {

    private static final int MAX_PALABRAS = 50;

    private final GeneradorIAPort generadorIAPort;

    public GenerarDescripcionService(GeneradorIAPort generadorIAPort) {
        this.generadorIAPort = generadorIAPort;
    }

    @Override
    public String generarDescripcion(String titulo) {

        if (titulo == null || titulo.isBlank()) {
            throw new OperacionInvalidaException(
                    "El título no puede estar vacío."
            );
        }

        String descripcion = generadorIAPort.generarDescripcion(titulo);

        if (descripcion == null || descripcion.isBlank()) {
            throw new IllegalStateException(
                    "No se pudo generar una descripción."
            );
        }

        long cantidadPalabras = descripcion.trim().split("\\s+").length;

        if (cantidadPalabras > MAX_PALABRAS) {
            throw new IllegalStateException(
                    "La descripción generada supera el máximo de 50 palabras."
            );
        }

        return descripcion;
    }
}