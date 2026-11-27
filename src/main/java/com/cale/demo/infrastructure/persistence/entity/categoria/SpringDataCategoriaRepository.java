package com.cale.demo.infrastructure.persistence.entity.categoria;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataCategoriaRepository extends JpaRepository<CategoriaJPAEntity, Long> {
}
