package com.cale.demo.application.excepciones;

public class CredencialesInvalidasException extends RuntimeException {

    public CredencialesInvalidasException(String mensaje){
        super(mensaje);
    }
}
