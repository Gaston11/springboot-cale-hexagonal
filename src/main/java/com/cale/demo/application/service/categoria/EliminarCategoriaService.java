package com.cale.demo.application.service.categoria;

import com.cale.demo.application.port.in.categoria.EliminarCategoriaUseCase;
import com.cale.demo.application.port.out.categoria.CategoriaRepositoryPort;
import com.cale.demo.domain.Categoria;
import com.cale.demo.exepciones.RecursoNoEncontradoException;
import org.springframework.stereotype.Service;

@Service
public class EliminarCategoriaService implements EliminarCategoriaUseCase {

    private final CategoriaRepositoryPort categoriaRepositoryPort;

    public EliminarCategoriaService(CategoriaRepositoryPort categoriaRepositoryPort){
        this.categoriaRepositoryPort = categoriaRepositoryPort;
    }

    @Override
    public void eliminarCategoria(Long id) {
        Categoria categoria = this.categoriaRepositoryPort.buscarPorId(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoria no encontrada"));

        this.categoriaRepositoryPort.eliminar(categoria);
    }
}
