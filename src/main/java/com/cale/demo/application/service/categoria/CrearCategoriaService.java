package com.cale.demo.application.service.categoria;

import com.cale.demo.application.port.in.categoria.CrearCategoriaUseCase;
import com.cale.demo.application.port.out.categoria.CategoriaRepositoryPort;
import com.cale.demo.domain.Categoria;
import org.springframework.stereotype.Service;

@Service
public class CrearCategoriaService implements CrearCategoriaUseCase {

    final private CategoriaRepositoryPort port;
    public CrearCategoriaService(CategoriaRepositoryPort port) {
        this.port = port;
    }

    @Override
    public Categoria create(String nombre) {
        Categoria categoria = new Categoria(nombre);
        return this.port.crear(categoria);
    }
}
