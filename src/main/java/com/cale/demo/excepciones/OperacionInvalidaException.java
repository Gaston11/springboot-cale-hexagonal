package com.cale.demo.excepciones;

public class OperacionInvalidaException extends RuntimeException{
    public OperacionInvalidaException(String mensaje){
        super(mensaje);
    }
}
