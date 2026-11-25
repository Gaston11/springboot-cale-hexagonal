package com.cale.demo.application.excepciones;

public class OperacionInvalidaException extends RuntimeException{
    public OperacionInvalidaException(String mensaje){
        super(mensaje);
    }
}
