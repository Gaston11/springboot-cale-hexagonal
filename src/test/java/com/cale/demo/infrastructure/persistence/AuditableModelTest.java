
package com.cale.demo.infrastructure.persistence;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class AuditableModelTest {

    // Implementación concreta para poder probar la clase abstracta
    static class AuditableModelTestImpl extends AuditableModel {
    }

    @Test
    void debeGuardarYObtenerFechasDeAuditoria() {

        // Arrange
        AuditableModel modelo = new AuditableModelTestImpl();

        LocalDateTime fechaCreacion =
                LocalDateTime.of(2026, 11, 12, 10, 30);

        LocalDateTime fechaModificacion =
                LocalDateTime.of(2026, 11, 12, 11, 45);

        // Act
        modelo.setFechaCreacion(fechaCreacion);
        modelo.setFechaModificacion(fechaModificacion);

        // Assert
        assertEquals(fechaCreacion, modelo.getFechaCreacion());
        assertEquals(fechaModificacion, modelo.getFechaModificacion());
    }

    @Test
    void fechasInicialmenteDebenSerNull() {

        // Arrange
        AuditableModel modelo = new AuditableModelTestImpl();

        // Assert
        assertNull(modelo.getFechaCreacion());
        assertNull(modelo.getFechaModificacion());
    }
}
