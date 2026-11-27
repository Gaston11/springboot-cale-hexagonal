package com.cale.demo.infrastructure.persistence.entity.post;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataPostRepository extends JpaRepository<PostJPAEntity, Long> {

    Page<PostJPAEntity> findByTituloContainingIgnoreCase(
            String titulo, Pageable pageable
    );

    Page<PostJPAEntity> findByUsuarioId(
            Long usuarioId, Pageable pageable
    );

    void deleteByUsuarioId(Long usuarioId);
}
