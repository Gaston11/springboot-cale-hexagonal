package com.cale.demo.infrastructure.persistence.entity.usuario;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataUsuarioRepository extends JpaRepository<UsuarioJPAEntity, Long> {

    UsuarioJPAEntity findByEmail(String mail);
}
