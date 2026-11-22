
package com.cale.demo.security;

import com.cale.demo.infrastructure.security.JwtService;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import io.jsonwebtoken.security.WeakKeyException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private static final String SECRET =
            "mi-clave-secreta-super-larga-para-tests-123456789";

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(SECRET);
    }

    @Test
    void generarTokenDevuelveTokenValido() {

        // Arrange
        String email = "pedro@email.com";

        // Act
        String token = jwtService.generarToken(email);

        // Assert
        assertNotNull(token);
        assertFalse(token.isBlank());
        assertEquals(email, jwtService.extraerEmail(token));
    }

    @Test
    void extraerEmailDevuelveEmailDelToken() {

        // Arrange
        String email = "usuario@email.com";
        String token = jwtService.generarToken(email);

        // Act
        String resultado = jwtService.extraerEmail(token);

        // Assert
        assertEquals(email, resultado);
    }

    @Test
    void extraerEmailConFirmaIncorrectaLanzaExcepcion() {

        // Arrange
        String otraClave =
                "otra-clave-secreta-super-larga-para-tests-987654321";

        String token = Jwts.builder()
                .setSubject("usuario@email.com")
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 60000))
                .signWith(
                        Keys.hmacShaKeyFor(
                                otraClave.getBytes(StandardCharsets.UTF_8)
                        ),
                        SignatureAlgorithm.HS256
                )
                .compact();

        // Act & Assert
        assertThrows(
                SignatureException.class,
                () -> jwtService.extraerEmail(token)
        );
    }

    @Test
    void extraerEmailConTokenVencidoLanzaExcepcion() {

        // Arrange
        Date fechaAnterior = new Date(System.currentTimeMillis() - 120000);

        String token = Jwts.builder()
                .setSubject("usuario@email.com")
                .setIssuedAt(fechaAnterior)
                .setExpiration(new Date(System.currentTimeMillis() - 60000))
                .signWith(
                        Keys.hmacShaKeyFor(
                                SECRET.getBytes(StandardCharsets.UTF_8)
                        ),
                        SignatureAlgorithm.HS256
                )
                .compact();

        // Act & Assert
        assertThrows(
                ExpiredJwtException.class,
                () -> jwtService.extraerEmail(token)
        );
    }

    @Test
    void generarTokenConClaveDemasiadoCortaLanzaExcepcion() {

        // Arrange
        JwtService servicioConClaveDebil =
                new JwtService("clave-corta");

        // Act & Assert
        assertThrows(
                WeakKeyException.class,
                () -> servicioConClaveDebil.generarToken("usuario@email.com")
        );
    }
}
