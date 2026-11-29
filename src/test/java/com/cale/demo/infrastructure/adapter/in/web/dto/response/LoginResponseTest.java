
package com.cale.demo.infrastructure.adapter.in.web.dto.response;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LoginResponseTest {

    @Test
    void obtenerTokenInicialmenteDevuelveNull() {

        // Arrange
        LoginResponse response = new LoginResponse();

        // Assert
        assertNull(response.getToken());
    }

    @Test
    void setterAsignaTokenCorrectamente() {

        // Arrange
        LoginResponse response = new LoginResponse();
        String token = "jwt-token-de-prueba";

        // Act
        response.setToken(token);

        // Assert
        assertEquals(token, response.getToken());
    }
}
