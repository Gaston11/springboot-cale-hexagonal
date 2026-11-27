package com.cale.demo.application.port.in.categoria;

import com.cale.demo.domain.Categoria;

public interface ObtenerCategoriaUseCase {

    Categoria obtenerCategoriaPorID(Long id);
}
