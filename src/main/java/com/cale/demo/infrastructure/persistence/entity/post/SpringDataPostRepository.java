package com.cale.demo.infrastructure.persistence.entity.post;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataPostRepository extends JpaRepository<PostJPAEntity, Long> {
}
