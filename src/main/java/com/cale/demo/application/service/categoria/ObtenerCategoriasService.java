package com.cale.demo.application.service.categoria;

import com.cale.demo.application.port.in.categoria.ObtenerCategoriasUseCase;
import com.cale.demo.application.port.out.categoria.CategoriaRepositoryPort;
import com.cale.demo.domain.Categoria;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ObtenerCategoriasService implements ObtenerCategoriasUseCase {

    final CategoriaRepositoryPort categoriaRepositoryPort;

    public ObtenerCategoriasService(CategoriaRepositoryPort categoriaRepositoryPort) {
        this.categoriaRepositoryPort = categoriaRepositoryPort;
    }

    @Override
    public List<Categoria> obtenerCategorias() {
        return this.categoriaRepositoryPort.obtenerCategorias();
    }
}
