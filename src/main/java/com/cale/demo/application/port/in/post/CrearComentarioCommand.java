package com.cale.demo.application.port.in.post;

public class CrearComentarioCommand {

    private final String comentario;

    public CrearComentarioCommand(String comentario) {
        this.comentario = comentario;
    }

    public String getComentario() {
        return comentario;
    }
}