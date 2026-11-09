package com.cale.demo.infrastructure.adapter.out;

import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.domain.Rol;
import com.cale.demo.domain.Usuario;
import com.cale.demo.exepciones.NoAutorizadoException;
import com.cale.demo.exepciones.RecursoNoEncontradoException;
import com.cale.demo.infrastructure.adapter.in.web.dto.request.RegisterRequest;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.PageResponse;
import com.cale.demo.infrastructure.persistence.entity.usuario.SpringDataUsuarioRepository;
import com.cale.demo.infrastructure.persistence.entity.usuario.UsuarioJPAEntity;
import org.springframework.data.domain.Page;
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
    public PageResponse<Usuario> obtenerUsuarios(Pageable pageable) {
        Page<UsuarioJPAEntity> usuarioJPAEntities = this.usuarioRepository.findAll(pageable);

        PageResponse<Usuario> usuariosPage = new PageResponse<>();
        List<Usuario> usuarios = new ArrayList<>();

        for (UsuarioJPAEntity entity : usuarioJPAEntities) {
            Usuario usuario = new Usuario(entity.getId(),entity.getNombre(),entity.getEmail(),
                    entity.getPrioridad(),entity.getApellido());
            usuarios.add(usuario);
        }

        usuariosPage.setContenido(usuarios);
        return usuariosPage;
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
    public Usuario guardar(RegisterRequest registerRequest) {
        UsuarioJPAEntity usuarioJPAEntity = new UsuarioJPAEntity();
        usuarioJPAEntity.setNombre(registerRequest.getNombre());
        usuarioJPAEntity.setEmail(registerRequest.getEmail());
        usuarioJPAEntity.setRol(Rol.USER); //todos son USER
        usuarioJPAEntity.setApellido(registerRequest.getApellido());
        usuarioJPAEntity.setPassword(registerRequest.getPassword());
        usuarioJPAEntity.setPrioridad(10); // todos empiezan con 10
        usuarioJPAEntity = this.usuarioRepository.save(usuarioJPAEntity);

        return new Usuario(usuarioJPAEntity.getId(),usuarioJPAEntity.getNombre(),usuarioJPAEntity.getEmail(),
                usuarioJPAEntity.getPrioridad(),usuarioJPAEntity.getApellido());
    }
}
