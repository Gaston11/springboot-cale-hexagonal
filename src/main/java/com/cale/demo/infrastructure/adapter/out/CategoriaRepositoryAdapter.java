package com.cale.demo.infrastructure.adapter.out;

import com.cale.demo.application.port.out.categoria.CategoriaRepositoryPort;
import com.cale.demo.domain.Categoria;
import com.cale.demo.infrastructure.persistence.entity.categoria.CategoriaJPAEntity;
import com.cale.demo.infrastructure.persistence.entity.categoria.SpringDataCategoriaRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class CategoriaRepositoryAdapter implements CategoriaRepositoryPort {

    private final SpringDataCategoriaRepository springDataCategoriaRepository;

    public CategoriaRepositoryAdapter(SpringDataCategoriaRepository springDataCategoriaRepository) {
        this.springDataCategoriaRepository = springDataCategoriaRepository;
    }

    @Override
    public Categoria crear(Categoria categoria) {
        CategoriaJPAEntity categoriaJPAEntity =
                new CategoriaJPAEntity(categoria.getNombre());

        CategoriaJPAEntity categoriaGuardada =
                springDataCategoriaRepository.save(categoriaJPAEntity);

        return new Categoria(
                categoriaGuardada.getId(),
                categoriaGuardada.getNombre()
        );
    }

    @Override
    public void eliminar(Categoria categoria) {
        this.springDataCategoriaRepository.deleteById(categoria.getId());
    }

    @Override
    public Optional<Categoria> buscarPorId(Long id) {
        return springDataCategoriaRepository.findById(id)
                .map(entity -> new Categoria(
                        entity.getId(),
                        entity.getNombre()
                ));
    }

    @Override
    public List<Categoria> obtenerCategorias() {
        List<CategoriaJPAEntity> categoriasJPAEntity = this.springDataCategoriaRepository.findAll();
        List<Categoria> categorias = new ArrayList<>();
        for (CategoriaJPAEntity entity : categoriasJPAEntity) {
            categorias.add(new Categoria(
                    entity.getId(),
                    entity.getNombre()
            ));
        }
        return categorias;
    }
}
