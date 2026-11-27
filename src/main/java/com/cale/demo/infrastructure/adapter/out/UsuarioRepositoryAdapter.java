package com.cale.demo.infrastructure.adapter.out;

import com.cale.demo.application.pagination.PageQuery;
import com.cale.demo.application.pagination.PageResult;
import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.domain.Usuario;
import com.cale.demo.application.excepciones.RecursoNoEncontradoException;
import com.cale.demo.infrastructure.persistence.entity.comentario.SpringDataComentarioRepository;
import com.cale.demo.infrastructure.persistence.entity.post.SpringDataPostRepository;
import com.cale.demo.infrastructure.persistence.entity.usuario.SpringDataUsuarioRepository;
import com.cale.demo.infrastructure.persistence.entity.usuario.UsuarioJPAEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class UsuarioRepositoryAdapter implements UsuarioRepositoryPort {

    private final SpringDataUsuarioRepository usuarioRepository;
    private final SpringDataPostRepository postRepository;
    private final SpringDataComentarioRepository comentarioRepository;

    public UsuarioRepositoryAdapter(SpringDataUsuarioRepository usuarioRepository,
                                    SpringDataPostRepository postRepository,
                                    SpringDataComentarioRepository comentarioRepository) {
        this.usuarioRepository = usuarioRepository;
        this.postRepository = postRepository;
        this.comentarioRepository = comentarioRepository;
    }

    @Override
    public Optional<Usuario> obtenerUsuarioPorMail(String mail) {
        UsuarioJPAEntity usuarioJPAEntity = this.usuarioRepository.findByEmail(mail);
        if (usuarioJPAEntity == null) {
           return Optional.empty();
        }

        return Optional.of(toDomainWithCredentials(usuarioJPAEntity));

    }

    @Override
    public Usuario obtenerUsuarioPorId(Long id) {
        Optional<UsuarioJPAEntity> usuarioJPAEntity = this.usuarioRepository.findById(id);

        if (usuarioJPAEntity.isEmpty()){
            throw new RecursoNoEncontradoException("No existe usuario con el id: " + id);
        }

        return toDomain(usuarioJPAEntity.get());
    }

    @Override
    public PageResult<Usuario> obtenerUsuarios(PageQuery pageQuery) {

        Pageable pageable = PageRequest.of(
                pageQuery.getPage(),
                pageQuery.getSize()
        );

        Page<UsuarioJPAEntity> usuarioJPAEntities =
                usuarioRepository.findAll(pageable);

        List<Usuario> usuarios = new ArrayList<>();

        for (UsuarioJPAEntity entity : usuarioJPAEntities) {
            usuarios.add(toDomain(entity));
        }

        return new PageResult<>(
                usuarios,
                usuarioJPAEntities.getNumber(),
                usuarioJPAEntities.getSize(),
                usuarioJPAEntities.getTotalElements(),
                usuarioJPAEntities.getTotalPages()
        );
    }

    @Override
    public List<Usuario> obtenerUsuariosPorPrioridad(Integer prioridad) {
        List<UsuarioJPAEntity> usuarioJPAEntityList = this.usuarioRepository.findByPrioridad(prioridad);

        List<Usuario> usuarios = new ArrayList<>();
        for (UsuarioJPAEntity entity : usuarioJPAEntityList) {
            usuarios.add(toDomain(entity));
        }
        return usuarios;
    }

    @Override
    @Transactional
    public void eliminarUsuario(Long id) {

        if (!this.usuarioRepository.existsById(id)) {
            throw new RecursoNoEncontradoException(
                    "Usuario no encontrado con el id: " + id
            );
        }

        // 1. Eliminar todos los comentarios escritos por el usuario.
        this.comentarioRepository.deleteByUsuarioId(id);

        // 2. Eliminar todos los comentarios de sus publicaciones.
        this.comentarioRepository.deleteByPost_Usuario_Id(id);

        // 3. Eliminar las publicaciones del usuario.
        this.postRepository.deleteByUsuarioId(id);

        // 4. Eliminar el usuario.
        this.usuarioRepository.deleteById(id);
    }

    @Override
    public Usuario actualizarPrioridad(Long id, Integer prioridad) {
        Optional<UsuarioJPAEntity> usuarioJPAEntity = this.usuarioRepository.findById(id);
        if (usuarioJPAEntity.isEmpty()){
            throw new RecursoNoEncontradoException("No existe usuario con el id: " + id);
        }

        usuarioJPAEntity.get().setPrioridad(prioridad);
        UsuarioJPAEntity usuarioJPAEntityActualizado = this.usuarioRepository.save(usuarioJPAEntity.get());

        return toDomain(usuarioJPAEntityActualizado);
    }

    @Override
    public Usuario guardar(Usuario usuario) {
        UsuarioJPAEntity usuarioJPAEntity = new UsuarioJPAEntity();
        usuarioJPAEntity.setNombre(usuario.getNombre());
        usuarioJPAEntity.setEmail(usuario.getEmail());
        usuarioJPAEntity.setRol(usuario.getRol());
        usuarioJPAEntity.setApellido(usuario.getApellido());
        usuarioJPAEntity.setPassword(usuario.getPassword());
        usuarioJPAEntity.setPrioridad(usuario.getPrioridad());

        usuarioJPAEntity = this.usuarioRepository.save(usuarioJPAEntity);

        return toDomain(usuarioJPAEntity);
    }

    private Usuario toDomain(UsuarioJPAEntity entity) {
        return new Usuario(
                entity.getId(),
                entity.getNombre(),
                entity.getEmail(),
                entity.getPrioridad(),
                entity.getApellido()
        );
    }

    private Usuario toDomainWithCredentials(UsuarioJPAEntity entity) {
        Usuario usuario = toDomain(entity);
        usuario.setRol(entity.getRol());
        usuario.setPassword(entity.getPassword());
        return usuario;
    }
}
