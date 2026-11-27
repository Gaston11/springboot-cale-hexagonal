package com.cale.demo.application.service.categoria;

import com.cale.demo.application.port.in.categoria.CrearCategoriaUseCase;
import com.cale.demo.application.port.out.categoria.CategoriaRepositoryPort;
import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.domain.Categoria;
import com.cale.demo.domain.Rol;
import com.cale.demo.domain.Usuario;
import com.cale.demo.application.excepciones.NoAutorizadoException;
import com.cale.demo.application.excepciones.RecursoNoEncontradoException;
import org.springframework.stereotype.Service;

@Service
public class CrearCategoriaService implements CrearCategoriaUseCase {

    private final CategoriaRepositoryPort categoriaRepositoryPort;
    private final UsuarioRepositoryPort usuarioRepositoryPort;

    public CrearCategoriaService(
            CategoriaRepositoryPort categoriaRepositoryPort,
            UsuarioRepositoryPort usuarioRepositoryPort) {

        this.categoriaRepositoryPort = categoriaRepositoryPort;
        this.usuarioRepositoryPort = usuarioRepositoryPort;
    }

    @Override
    public Categoria create(String nombre, String email) {

        Usuario usuario = usuarioRepositoryPort.obtenerUsuarioPorMail(email)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException("Usuario no encontrado"));

        if (usuario.getRol() != Rol.ADMIN) {
            throw new NoAutorizadoException("No puedes crear categoria");
        }

        Categoria categoria = new Categoria(nombre);

        return categoriaRepositoryPort.crear(categoria);
    }
}