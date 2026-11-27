package com.cale.demo.application.excepciones;

public class NoAutorizadoException extends RuntimeException{
    public NoAutorizadoException(String mensaje){
        super(mensaje);
    }


}
