package com.cale.demo.application.port.in.categoria;

import com.cale.demo.domain.Categoria;

import java.util.List;

public interface ObtenerCategoriasUseCase {
    List<Categoria> obtenerCategorias();
}
