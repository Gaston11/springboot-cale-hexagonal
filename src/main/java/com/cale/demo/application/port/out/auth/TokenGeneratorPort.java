package com.cale.demo.application.port.out.auth;

public interface TokenGeneratorPort {
    String generateToken(String email);
}
