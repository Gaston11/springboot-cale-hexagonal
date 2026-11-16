
package com.cale.demo.application.port.in.post;

import java.util.Set;

public class ActualizarPostCommand {

    private final String titulo;
    private final String descripcion;
    private final Set<Long> categoriaIds;

    public ActualizarPostCommand(
            String titulo,
            String descripcion,
            Set<Long> categoriaIds) {

        this.titulo = titulo;
        this.descripcion = descripcion;
        this.categoriaIds = categoriaIds;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public Set<Long> getCategoriaIds() {
        return categoriaIds;
    }
}
