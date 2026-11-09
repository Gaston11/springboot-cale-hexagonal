package com.cale.demo.excepciones;

public class CredencialesInvalidasException extends RuntimeException {

    public CredencialesInvalidasException(String mensaje){
        super(mensaje);
    }
}
