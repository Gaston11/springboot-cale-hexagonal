package com.cale.demo.domain;

public class Categoria {

    private Long id;
    private String nombre;

    public Categoria(Long id, String nombre) {
        this.nombre = nombre;
        this.id = id;
    }

    public Categoria(String nombre) {
        this.nombre = nombre;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
}
