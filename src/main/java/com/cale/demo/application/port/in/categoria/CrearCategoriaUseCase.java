package com.cale.demo.application.port.in.categoria;

import com.cale.demo.domain.Categoria;

public interface CrearCategoriaUseCase {

    Categoria create(String nombre, String email);
}
