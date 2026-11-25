package com.cale.demo.application.service.categoria;

import com.cale.demo.application.port.in.categoria.ObtenerCategoriaUseCase;
import com.cale.demo.application.port.out.categoria.CategoriaRepositoryPort;
import com.cale.demo.domain.Categoria;
import com.cale.demo.application.excepciones.RecursoNoEncontradoException;
import org.springframework.stereotype.Service;

@Service
public class ObtenerCategoriaService implements ObtenerCategoriaUseCase {

    private final CategoriaRepositoryPort categoriaRepositoryPort;

    public ObtenerCategoriaService(CategoriaRepositoryPort categoriaRepositoryPort) {
        this.categoriaRepositoryPort = categoriaRepositoryPort;
    }

    @Override
    public Categoria obtenerCategoriaPorID(Long id) {
        return this.categoriaRepositoryPort.buscarPorId(id).orElseThrow(
                () -> new RecursoNoEncontradoException("Categoria no encontrada")
        );
    }
}
