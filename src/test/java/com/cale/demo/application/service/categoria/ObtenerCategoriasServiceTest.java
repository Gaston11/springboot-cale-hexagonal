package com.cale.demo.application.service.categoria;

import com.cale.demo.application.port.out.categoria.CategoriaRepositoryPort;
import com.cale.demo.domain.Categoria;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class ObtenerCategoriasServiceTest {

    @Test
    void obtenerCategorias(){
        CategoriaRepositoryPort port =
                Mockito.mock(CategoriaRepositoryPort.class);

        ObtenerCategoriasService service =
                new ObtenerCategoriasService(port);

        when(port.obtenerCategorias())
                .thenReturn(List.of(new Categoria("Java")));

        List<Categoria> categorias = service.obtenerCategorias();

        verify(port).obtenerCategorias();
        Assertions.assertNotNull(categorias);
        Assertions.assertEquals("Java",categorias.get(0).getNombre());
    }
}
