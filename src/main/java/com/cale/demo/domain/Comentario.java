package com.cale.demo.domain;

public class Comentario {

    private Long id;
    private String comentario;
    private Usuario usuario;
    private Post post;

    public Comentario(Long id, String comentario, Usuario usuario, Post post) {
        this.id = id;
        this.comentario = comentario;
        this.usuario = usuario;
        this.post = post;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getComentario() {
        return comentario;
    }

    public void setComentario(String comentario) {
        this.comentario = comentario;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Post getPost() {
        return post;
    }

    public void setPost(Post post) {
        this.post = post;
    }
}
