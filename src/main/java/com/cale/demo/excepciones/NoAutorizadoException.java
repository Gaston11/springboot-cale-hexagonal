package com.cale.demo.excepciones;

public class NoAutorizadoException extends RuntimeException{
    public NoAutorizadoException(String mensaje){
        super(mensaje);
    }


}
