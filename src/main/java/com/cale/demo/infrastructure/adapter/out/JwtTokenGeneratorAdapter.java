package com.cale.demo.infrastructure.adapter.out;

import com.cale.demo.application.port.out.auth.TokenGeneratorPort;
import com.cale.demo.infrastructure.security.JwtService;
import org.springframework.stereotype.Component;

@Component
public class JwtTokenGeneratorAdapter implements TokenGeneratorPort {

    private final JwtService jwtService;

    public JwtTokenGeneratorAdapter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    public String generateToken(String email) {
        return jwtService.generarToken(email);
    }
}