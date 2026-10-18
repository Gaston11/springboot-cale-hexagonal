package com.cale.demo.infrastructure.persistence.entity.usuario;

import com.cale.demo.domain.Rol;
import com.cale.demo.infrastructure.persistence.AuditableModel;
import com.cale.demo.infrastructure.persistence.entity.post.PostJPAEntity;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.util.List;

@Entity
@Table(name = "usuario")
public class UsuarioJPAEntity extends AuditableModel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(unique = true, nullable = false)
    private Long id;

    @NotNull
    @NotBlank
    private String nombre;
    @NotNull
    @NotBlank
    @Email
    @Column(unique = true)
    private String email;
    @NotNull
    @Min(1)
    @Max(10)
    private Integer prioridad;
    @NotNull
    @NotBlank
    private String apellido;

    @NotNull
    @NotBlank
    private String password;

    @Enumerated(EnumType.STRING)
    private Rol rol;

    @OneToMany(mappedBy = "usuario",cascade = CascadeType.REMOVE, orphanRemoval = true)
    @JsonIgnore
    private List<PostJPAEntity> posts;

    public List<PostJPAEntity> getPosts() {
        return posts;
    }

    public void setPosts(List<PostJPAEntity> posts) {
        this.posts = posts;
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Integer getPrioridad() {
        return prioridad;
    }

    public void setPrioridad(Integer prioridad) {
        this.prioridad = prioridad;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Rol getRol() {
        return rol;
    }

    public void setRol(Rol rol) {
        this.rol = rol;
    }
}
