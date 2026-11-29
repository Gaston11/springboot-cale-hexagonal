package com.cale.demo.application.excepciones;

public class ErrorProveedorIAException extends RuntimeException {

    public enum Tipo {
        BAD_GATEWAY,
        SERVICE_UNAVAILABLE,
        GATEWAY_TIMEOUT
    }

    private final Tipo tipo;

    public ErrorProveedorIAException(String mensaje, Tipo tipo) {
        super(mensaje);
        this.tipo = tipo;
    }

    public ErrorProveedorIAException(String mensaje, Tipo tipo, Throwable causa) {
        super(mensaje, causa);
        this.tipo = tipo;
    }

    public Tipo getTipo() {
        return tipo;
    }
}