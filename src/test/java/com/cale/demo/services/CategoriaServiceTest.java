package com.cale.demo.services;

import com.cale.demo.domain.Categoria;
import com.cale.demo.domain.Usuario;
import com.cale.demo.exepciones.NoAutorizadoException;
import com.cale.demo.exepciones.RecursoNoEncontradoException;
import com.cale.demo.domain.Rol;
import com.cale.demo.repositories.CategoriaRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CategoriaServiceTest {

    /*
    @Mock
    private CategoriaRepository categoriaRepository;
    @Mock
    private CurrentUserService currentUserService;

    @InjectMocks
    private CategoriaService categoriaService;

    @Test
    public void obtenerCategoriaPoIdNoDebeLanzarExcepcion() {

        Categoria categoria = new Categoria();
        categoria.setId(1L);
        categoria.setNombre("Categoria 1");

        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));
        Assertions.assertDoesNotThrow(()-> categoriaService.obtenerCategoriaPorID(1L));
        verify(categoriaRepository).findById(1L);

    }

    @Test
    public void obtenerCategoriaDebeLanzarExcepcionSiNoExiste() {

        when(categoriaRepository.findById(999L)).
                thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class,
                () -> categoriaService.obtenerCategoriaPorID(999L));

    }

    @Test
    public void obtenerCategoriasNoDebeLanzarExcepcion() {

        Categoria categoria = new Categoria();
        categoria.setId(1L);
        categoria.setNombre("Categoria 1");

        when(categoriaRepository.findAll()).thenReturn(List.of(categoria));
        Assertions.assertDoesNotThrow(()-> categoriaService.obtenerCategorias());
        verify(categoriaRepository).findAll();

    }

    @Test
    public void eliminarCategoriaDebeLanzarExcepcionSiNoExiste() {

        when(categoriaRepository.findById(999L)).
                thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class,
                () -> categoriaService.eliminarCategoria(999L));
        verify(categoriaRepository).findById(999L);
    }

    @Test
    public void eliminarCategoriaPorAdminNoDebeLanzarExcepcionSiExiste() {

        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setRol(Rol.ADMIN);

        Categoria categoria = new Categoria();
        categoria.setId(1L);
        categoria.setNombre("Categoria 1");

        when(categoriaRepository.findById(1L)).
                thenReturn(Optional.of(categoria));
        when(currentUserService.getCurrentUser()).thenReturn(usuario);

        Assertions.assertDoesNotThrow(() -> categoriaService.eliminarCategoria(1L));

        verify(categoriaRepository).findById(1L);
        verify(categoriaRepository).deleteById(1L);
    }

    @Test
    public void crearCategoriaPorAdminDebeGuardarCategoria() {

        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setRol(Rol.ADMIN);

        Categoria categoria = new Categoria();
        categoria.setId(1L);
        categoria.setNombre("Categoria 1");

        when(categoriaRepository.save(categoria)).thenReturn(categoria);
        when(currentUserService.getCurrentUser()).thenReturn(usuario);

        Categoria resultado =
                categoriaService.guardarCategoria(categoria);

        Assertions.assertNotNull(resultado);
        Assertions.assertEquals(1L, resultado.getId());
        Assertions.assertEquals("Categoria 1", resultado.getNombre());

        verify(categoriaRepository).save(categoria);
    }

    @Test
    public void eliminarCategoriaPorUserDebeLanzarExcepcion() {

        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setRol(Rol.USER);

        Categoria categoria = new Categoria();
        categoria.setId(1L);
        categoria.setNombre("Categoria 1");

        when(categoriaRepository.findById(1L)).
                thenReturn(Optional.of(categoria));
        when(currentUserService.getCurrentUser()).thenReturn(usuario);

        Assertions.assertThrows(NoAutorizadoException.class,
                () -> categoriaService.eliminarCategoria(1L));

        verify(categoriaRepository).findById(1L);
        verify(categoriaRepository, never()).deleteById(1L);
    }

    @Test
    public void crearCategoriaPorUserDebeLanzarExcepcion() {

        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setRol(Rol.USER);

        Categoria categoria = new Categoria();
        categoria.setId(1L);
        categoria.setNombre("Categoria 1");

        when(currentUserService.getCurrentUser()).thenReturn(usuario);
        Assertions.assertThrows(NoAutorizadoException.class,
                ()-> categoriaService.guardarCategoria(categoria));

        verify(categoriaRepository, never()).save(categoria);
    }


     */


}
