package com.cale.demo.repositories;

import com.cale.demo.domain.Comentario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Set;

@Repository
public interface ComentarioRepository extends JpaRepository<Comentario, Long> {

    Set<Comentario> findByPostId(Long id);
}
