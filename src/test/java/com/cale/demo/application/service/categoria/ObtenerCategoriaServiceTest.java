
package com.cale.demo.application.service.categoria;

import com.cale.demo.application.port.out.categoria.CategoriaRepositoryPort;
import com.cale.demo.domain.Categoria;
import com.cale.demo.application.excepciones.RecursoNoEncontradoException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ObtenerCategoriaServiceTest {

    @Mock
    private CategoriaRepositoryPort categoriaRepositoryPort;

    @InjectMocks
    private ObtenerCategoriaService obtenerCategoriaService;


    @Test
    void obtenerCategoriaExistenteDevuelveCategoria() {

        // Arrange
        Categoria categoria = new Categoria(1L, "Java");

        when(categoriaRepositoryPort.buscarPorId(1L))
                .thenReturn(Optional.of(categoria));

        // Act
        Categoria resultado =
                obtenerCategoriaService.obtenerCategoriaPorID(1L);

        // Assert
        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        assertEquals("Java", resultado.getNombre());

        verify(categoriaRepositoryPort).buscarPorId(1L);
    }


    @Test
    void obtenerCategoriaInexistenteLanzaExcepcion() {

        // Arrange
        when(categoriaRepositoryPort.buscarPorId(99L))
                .thenReturn(Optional.empty());

        // Act & Assert
        RecursoNoEncontradoException excepcion = assertThrows(
                RecursoNoEncontradoException.class,
                () -> obtenerCategoriaService.obtenerCategoriaPorID(99L)
        );

        assertEquals(
                "Categoria no encontrada",
                excepcion.getMessage()
        );

        verify(categoriaRepositoryPort).buscarPorId(99L);
    }
}
