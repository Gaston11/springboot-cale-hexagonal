package com.cale.demo.application.port.out.auth;

public interface PasswordEncoderPort {

    String encode(String password);
    boolean matches(String rawPassword, String encodedPassword);
}
