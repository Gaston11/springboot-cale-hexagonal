package com.cale.demo.infrastructure.adapter.out;

import com.cale.demo.domain.Categoria;
import com.cale.demo.infrastructure.persistence.entity.categoria.CategoriaJPAEntity;
import com.cale.demo.infrastructure.persistence.entity.categoria.SpringDataCategoriaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoriaRepositoryAdapterTest {

    @Mock
    private SpringDataCategoriaRepository categoriaRepository;

    @InjectMocks
    private CategoriaRepositoryAdapter adapter;

    @Test
    void deberiaCrearCategoriaCorrectamente() {

        Categoria categoria = new Categoria("Tecnologia");

        CategoriaJPAEntity categoriaEntity =
                new CategoriaJPAEntity("Tecnologia");

        when(categoriaRepository.save(any(CategoriaJPAEntity.class)))
                .thenReturn(categoriaEntity);

        Categoria resultado = adapter.crear(categoria);

        assertNotNull(resultado);
        assertEquals("Tecnologia", resultado.getNombre());

        ArgumentCaptor<CategoriaJPAEntity> captor =
                ArgumentCaptor.forClass(CategoriaJPAEntity.class);

        verify(categoriaRepository).save(captor.capture());

        assertEquals("Tecnologia", captor.getValue().getNombre());
    }

    @Test
    void deberiaEliminarCategoriaCorrectamente() {

        Categoria categoria = new Categoria("Tecnologia");

        adapter.eliminar(categoria);

        ArgumentCaptor<CategoriaJPAEntity> captor =
                ArgumentCaptor.forClass(CategoriaJPAEntity.class);

        verify(categoriaRepository).delete(captor.capture());

        assertEquals("Tecnologia", captor.getValue().getNombre());
    }

    @Test
    void deberiaBuscarCategoriaPorIdCorrectamente() {

        CategoriaJPAEntity categoriaEntity =
                new CategoriaJPAEntity("Tecnologia");

        when(categoriaRepository.findById(1L))
                .thenReturn(Optional.of(categoriaEntity));

        Optional<Categoria> resultado = adapter.buscarPorId(1L);

        assertTrue(resultado.isPresent());
        assertEquals("Tecnologia", resultado.get().getNombre());

        verify(categoriaRepository).findById(1L);
    }

    @Test
    void deberiaRetornarOptionalVacioCuandoCategoriaNoExiste() {

        when(categoriaRepository.findById(99L))
                .thenReturn(Optional.empty());

        Optional<Categoria> resultado = adapter.buscarPorId(99L);

        assertTrue(resultado.isEmpty());

        verify(categoriaRepository).findById(99L);
    }

    @Test
    void deberiaObtenerTodasLasCategoriasCorrectamente() {

        CategoriaJPAEntity tecnologia =
                new CategoriaJPAEntity("Tecnologia");

        CategoriaJPAEntity deportes =
                new CategoriaJPAEntity("Deportes");

        when(categoriaRepository.findAll())
                .thenReturn(List.of(tecnologia, deportes));

        List<Categoria> resultado = adapter.obtenerCategorias();

        assertNotNull(resultado);
        assertEquals(2, resultado.size());

        assertEquals("Tecnologia", resultado.get(0).getNombre());
        assertEquals("Deportes", resultado.get(1).getNombre());

        verify(categoriaRepository).findAll();
    }
}