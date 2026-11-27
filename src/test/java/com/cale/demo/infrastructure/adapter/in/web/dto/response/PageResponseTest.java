
package com.cale.demo.infrastructure.adapter.in.web.dto.response;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PageResponseTest {

    @Test
    void constructorVacioInicializaLosValoresPorDefecto() {

        // Arrange
        PageResponse<String> response = new PageResponse<>();

        // Assert
        assertNull(response.getContenido());
        assertEquals(0, response.getPaginaActual());
        assertEquals(0, response.getTamanioPagina());
        assertNull(response.getTotalElementos());
        assertEquals(0, response.getTotalPaginas());
    }

    @Test
    void constructorCompletoAsignaTodosLosAtributos() {

        // Arrange
        List<String> contenido = List.of("Java", "Spring", "Hibernate");

        // Act
        PageResponse<String> response = new PageResponse<>(
                contenido,
                1,
                10,
                30L,
                3
        );

        // Assert
        assertEquals(contenido, response.getContenido());
        assertEquals(1, response.getPaginaActual());
        assertEquals(10, response.getTamanioPagina());
        assertEquals(30L, response.getTotalElementos());
        assertEquals(3, response.getTotalPaginas());
    }

    @Test
    void settersActualizanTodosLosAtributos() {

        // Arrange
        PageResponse<String> response = new PageResponse<>();
        List<String> contenido = List.of("Java", "Spring");

        // Act
        response.setContenido(contenido);
        response.setPaginaActual(2);
        response.setTamanioPagina(20);
        response.setTotalElementos(40L);
        response.setTotalPaginas(2);

        // Assert
        assertEquals(contenido, response.getContenido());
        assertEquals(2, response.getPaginaActual());
        assertEquals(20, response.getTamanioPagina());
        assertEquals(40L, response.getTotalElementos());
        assertEquals(2, response.getTotalPaginas());
    }
}
