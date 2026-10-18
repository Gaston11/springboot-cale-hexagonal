package com.cale.demo.services;

import com.cale.demo.domain.Categoria;
import com.cale.demo.domain.Usuario;
import com.cale.demo.exepciones.NoAutorizadoException;
import com.cale.demo.exepciones.RecursoNoEncontradoException;
import com.cale.demo.domain.Rol;
import com.cale.demo.repositories.CategoriaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoriaService {

    @Autowired
    private CategoriaRepository categoriaRepository;
    private final CurrentUserService currentUserService;

    public CategoriaService(CategoriaRepository categoriaRepository, CurrentUserService currentUserService) {
        this.categoriaRepository = categoriaRepository;
        this.currentUserService = currentUserService;
    }

    public List<Categoria> obtenerCategorias() {
        return categoriaRepository.findAll();
    }

    public Categoria guardarCategoria(Categoria categoria) {
        Usuario usuario = this.currentUserService.getCurrentUser();
        if (usuario.getRol() != Rol.ADMIN){
            throw new NoAutorizadoException("No puedes crear categoria");
        }
        return categoriaRepository.save(categoria);
    }

    public Categoria obtenerCategoriaPorID(Long id) {
        return categoriaRepository.findById(id).
                orElseThrow(() ->
                        new RecursoNoEncontradoException("Categoria no encontrada"));
    }

    public void eliminarCategoria(Long id) {
        this.obtenerCategoriaPorID(id);
        Usuario usuario = this.currentUserService.getCurrentUser();
        if (usuario.getRol() != Rol.ADMIN){
            throw new NoAutorizadoException("No puedes eliminar categoria");
        }
        categoriaRepository.deleteById(id);
    }
}
