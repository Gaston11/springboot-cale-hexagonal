package com.cale.demo.infrastructure.persistence.entity.usuario;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SpringDataUsuarioRepository extends JpaRepository<UsuarioJPAEntity, Long> {

    UsuarioJPAEntity findByEmail(String mail);

    List<UsuarioJPAEntity> findByPrioridad(Integer prioridad);
}
