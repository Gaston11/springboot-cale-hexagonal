package com.cale.demo.infrastructure.persistence.entity.comentario;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Set;

public interface SpringDataComentarioRepository extends JpaRepository<ComentarioJPAEntity, Long> {
    List<ComentarioJPAEntity> findByPostId(Long id);
}
