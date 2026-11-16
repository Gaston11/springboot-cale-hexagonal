package com.cale.demo.infrastructure.adapter.out;

import com.cale.demo.application.pagination.PageQuery;
import com.cale.demo.application.pagination.PageResult;
import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.domain.Rol;
import com.cale.demo.domain.Usuario;
import com.cale.demo.excepciones.RecursoNoEncontradoException;
import com.cale.demo.infrastructure.adapter.in.web.dto.request.RegisterRequest;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.PageResponse;
import com.cale.demo.infrastructure.persistence.entity.usuario.SpringDataUsuarioRepository;
import com.cale.demo.infrastructure.persistence.entity.usuario.UsuarioJPAEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class UsuarioRepositoryAdapter implements UsuarioRepositoryPort {

    final SpringDataUsuarioRepository usuarioRepository;

    public UsuarioRepositoryAdapter(SpringDataUsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public Optional<Usuario> obtenerUsuarioPorMail(String mail) {
        UsuarioJPAEntity usuarioJPAEntity = this.usuarioRepository.findByEmail(mail);
        if (usuarioJPAEntity == null) {
           return Optional.empty();
        }

        Usuario usuario = new Usuario(usuarioJPAEntity.getId(),usuarioJPAEntity.getNombre(),
                usuarioJPAEntity.getEmail(),usuarioJPAEntity.getPrioridad(),usuarioJPAEntity.getApellido());

        usuario.setRol(usuarioJPAEntity.getRol());
        usuario.setPassword(usuarioJPAEntity.getPassword());
        return Optional.of(usuario);

    }

    @Override
    public Usuario obtenerUsuarioPorId(Long id) {
        Optional<UsuarioJPAEntity> usuarioJPAEntity = this.usuarioRepository.findById(id);

        if (usuarioJPAEntity.isEmpty()){
            throw new RecursoNoEncontradoException("No existe usuario con el id: " + id);
        }

        return new Usuario(usuarioJPAEntity.get().getId(), usuarioJPAEntity.get().getNombre(),
                usuarioJPAEntity.get().getEmail(),usuarioJPAEntity.get().getPrioridad(),
                usuarioJPAEntity.get().getApellido());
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
            Usuario usuario = new Usuario(
                    entity.getId(),
                    entity.getNombre(),
                    entity.getEmail(),
                    entity.getPrioridad(),
                    entity.getApellido()
            );

            usuarios.add(usuario);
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
            Usuario usuario = new Usuario(entity.getId(),entity.getNombre(),
                    entity.getEmail(),entity.getPrioridad(),entity.getApellido());
            usuarios.add(usuario);
        }
        return usuarios;
    }

    @Override
    public void eliminarUsuario(Long id) {

        if (!this.usuarioRepository.existsById(id)) {
            throw new RecursoNoEncontradoException("Usuario no encontrado con el id: " + id);
        }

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

        return new Usuario(usuarioJPAEntityActualizado.getId(),usuarioJPAEntityActualizado.getNombre(),
                usuarioJPAEntityActualizado.getEmail(),usuarioJPAEntityActualizado.getPrioridad(),usuarioJPAEntityActualizado.getApellido());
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

        return new Usuario(
                usuarioJPAEntity.getId(),
                usuarioJPAEntity.getNombre(),
                usuarioJPAEntity.getEmail(),
                usuarioJPAEntity.getPrioridad(),
                usuarioJPAEntity.getApellido()
        );
    }
}
