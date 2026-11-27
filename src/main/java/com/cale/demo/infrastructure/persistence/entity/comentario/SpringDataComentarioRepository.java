package com.cale.demo.infrastructure.persistence.entity.comentario;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SpringDataComentarioRepository extends JpaRepository<ComentarioJPAEntity, Long> {

    List<ComentarioJPAEntity> findByPostId(Long postId);

    void deleteByUsuarioId(Long usuarioId);

    void deleteByPost_Usuario_Id(Long usuarioId);
}
