package com.cale.demo.domain;

import java.util.HashSet;
import java.util.Set;

public class Post {

    private Long id;
    private String titulo;
    private String descripcion;
    private Usuario usuario;
    private Set<Categoria> categorias;

    public Post(String titulo, String descripcion, Usuario usuario, Set<Categoria> categorias) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.usuario = usuario;
        this.categorias = new HashSet<>(categorias);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Set<Categoria> getCategorias() {
        return new HashSet<>(categorias);
    }

    public void setCategorias(Set<Categoria> categorias) {
        this.categorias = categorias;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public void actualizar(
            String titulo,
            String descripcion,
            Set<Categoria> categorias) {

        this.titulo = titulo;
        this.descripcion = descripcion;
        this.categorias = new HashSet<>(categorias);
    }
}
