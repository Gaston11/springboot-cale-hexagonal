package com.cale.demo.infrastructure.persistence.entity.categoria;

import com.cale.demo.infrastructure.persistence.AuditableModel;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import org.jspecify.annotations.NonNull;

@Entity
@Table(name = "categoria")
public class CategoriaJPAEntity extends AuditableModel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    @NotBlank
    private String nombre;

    protected CategoriaJPAEntity() {}

    public CategoriaJPAEntity(String nombre) {
        this.nombre = nombre;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
}
