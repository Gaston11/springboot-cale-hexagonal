package com.cale.demo.hexagonal.application;

import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.application.service.categoria.CrearCategoriaService;
import com.cale.demo.application.port.out.categoria.CategoriaRepositoryPort;
import com.cale.demo.application.service.categoria.EliminarCategoriaService;
import com.cale.demo.application.service.categoria.ObtenerCategoriaService;
import com.cale.demo.application.service.categoria.ObtenerCategoriasService;
import com.cale.demo.domain.Categoria;
import com.cale.demo.domain.Rol;
import com.cale.demo.domain.Usuario;
import com.cale.demo.excepciones.RecursoNoEncontradoException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class CategoriaServiceTest {

    @Test
    void crearYGuardarCategoria() {

        CategoriaRepositoryPort port = Mockito.mock(CategoriaRepositoryPort.class);
        UsuarioRepositoryPort repositoryPort = Mockito.mock(UsuarioRepositoryPort.class);
        CrearCategoriaService service = new CrearCategoriaService(port,repositoryPort);

        Usuario usuario = new Usuario(10L,"Gastón","mail@mail.com",10,"apellido");
        usuario.setRol(Rol.ADMIN);
        when(repositoryPort.obtenerUsuarioPorMail("mail@mail.com")).thenReturn(Optional.of(usuario));

        service.create("Java","mail@mail.com");

        verify(port).crear(
                argThat(categoria ->
                        categoria.getNombre().equals("Java"))
        );
    }

    @Test
    void eliminarCategoria() {
        CategoriaRepositoryPort port = Mockito.mock(CategoriaRepositoryPort.class);
        UsuarioRepositoryPort repositoryPort = Mockito.mock(UsuarioRepositoryPort.class);
        EliminarCategoriaService service = new EliminarCategoriaService(port,repositoryPort);

        Categoria categoria = new Categoria("Java");
        Usuario usuario = new Usuario(10L,"Gastón","mail@mail.com",10,"apellido");
        usuario.setRol(Rol.ADMIN);
        when(repositoryPort.obtenerUsuarioPorMail("mail@mail.com")).thenReturn(Optional.of(usuario));
        when(port.buscarPorId(1L))
                .thenReturn(Optional.of(categoria));

        service.eliminarCategoria(1L,"mail@mail.com");

        verify(port).buscarPorId(1L);
        verify(port).eliminar(categoria);

    }

    @Test
    void obtenerCategoriaPorId() {
        CategoriaRepositoryPort port = Mockito.mock(CategoriaRepositoryPort.class);
        ObtenerCategoriaService service = new ObtenerCategoriaService(port);

        when(port.buscarPorId(1L)).thenReturn(Optional.of(new Categoria("Java")));
        service.obtenerCategoriaPorID(1L);
        verify(port).buscarPorId(1L);
    }

    @Test
    void obtenerCategoriaPorIdLanzaExeptionSiNoExiste() {
        CategoriaRepositoryPort port = Mockito.mock(CategoriaRepositoryPort.class);
        ObtenerCategoriaService service = new ObtenerCategoriaService(port);

        when(port.buscarPorId(99L)).thenThrow(RecursoNoEncontradoException.class);

        assertThrows(
                RecursoNoEncontradoException.class,
                () -> service.obtenerCategoriaPorID(99L)
        );

        verify(port).buscarPorId(99L);
    }

    @Test
    void obtenerCategorias(){
        CategoriaRepositoryPort port = Mockito.mock(CategoriaRepositoryPort.class);
        ObtenerCategoriasService service = new ObtenerCategoriasService(port);

        when(port.obtenerCategorias()).thenReturn(List.of(new Categoria("Java")));
        List<Categoria> categorias = service.obtenerCategorias();
        verify(port).obtenerCategorias();
        Assertions.assertNotNull(categorias);
    }
}
