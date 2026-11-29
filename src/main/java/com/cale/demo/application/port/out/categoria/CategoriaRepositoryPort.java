package com.cale.demo.application.port.out.categoria;

import com.cale.demo.domain.Categoria;

import java.util.List;
import java.util.Optional;

public interface CategoriaRepositoryPort {
    Categoria crear(Categoria categoria);

    void eliminar(Categoria categoria);

    Optional<Categoria> buscarPorId(Long id);

    List<Categoria> obtenerCategorias();
}
