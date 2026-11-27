package com.cale.demo.infrastructure.persistence.entity.comentario;

import com.cale.demo.infrastructure.persistence.AuditableModel;
import com.cale.demo.infrastructure.persistence.entity.post.PostJPAEntity;
import com.cale.demo.infrastructure.persistence.entity.usuario.UsuarioJPAEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;


@Entity
@Table(name = "comentario_model")
public class ComentarioJPAEntity extends AuditableModel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(unique = true, nullable = false)
    private Long id;

    @NotNull
    @NotBlank
    private String comentario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private UsuarioJPAEntity usuario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "post_id", nullable = false)
    private PostJPAEntity post;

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

    public UsuarioJPAEntity getUsuario() {
        return usuario;
    }

    public void setUsuario(UsuarioJPAEntity usuario) {
        this.usuario = usuario;
    }

    public PostJPAEntity getPost() {
        return post;
    }

    public void setPost(PostJPAEntity post) {
        this.post = post;
    }
}
