
package com.cale.demo.infrastructure.adapter.in.web.mapper;

import com.cale.demo.application.port.in.post.CrearPostCommand;
import com.cale.demo.domain.Categoria;
import com.cale.demo.domain.Post;
import com.cale.demo.domain.Usuario;
import com.cale.demo.infrastructure.adapter.in.web.dto.request.PostRequestDto;
import com.cale.demo.infrastructure.adapter.in.web.dto.response.PostResponseDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class PostWebMapperTest {

    private PostWebMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new PostWebMapper();
    }

    @Test
    void toCommandConvierteDtoCorrectamente() {

        // Arrange: preparamos el DTO
        PostRequestDto dto = new PostRequestDto();
        dto.setTitulo("Mi primer post");
        dto.setDescripcion("Contenido de prueba");
        dto.setCategoriaIds(Set.of(1L, 2L));

        // Act: ejecutamos la conversión
        CrearPostCommand command = mapper.toCommand(dto);

        // Assert: verificamos el resultado
        assertEquals("Mi primer post", command.getTitulo());
        assertEquals("Contenido de prueba", command.getDescripcion());
        assertEquals(Set.of(1L, 2L), command.getCategoriaIds());
    }

    @Test
    void toResponseConviertePostCorrectamente() {

        // Arrange: creamos el usuario
        Usuario usuario = new Usuario(
                10L,
                "Pedro",
                "pedro@email.com",
                10,
                "Gonzalez"
        );

        // Creamos las categorías
        Set<Categoria> categorias = Set.of(
                new Categoria(1L, "Java"),
                new Categoria(2L, "Spring")
        );

        // Creamos el post
        Post post = new Post(
                "Aprendiendo Spring Boot",
                "Contenido sobre Spring Boot",
                usuario,
                categorias
        );

        post.setId(100L);

        // Act: ejecutamos la conversión
        PostResponseDto response = mapper.toResponse(post);

        // Assert: verificamos los datos del post
        assertEquals(100L, response.getId());
        assertEquals("Aprendiendo Spring Boot", response.getTitulo());
        assertEquals("Contenido sobre Spring Boot", response.getDescripcion());

        // Verificamos los datos del usuario
        assertNotNull(response.getUsuario());
        assertEquals(10L, response.getUsuario().getId());
        assertEquals("Pedro", response.getUsuario().getNombre());

        // Verificamos las categorías
        assertEquals(
                Set.of("Java", "Spring"),
                response.getNombreCategorias()
        );
    }

    @Test
    void toResponseSinCategoriasDevuelveConjuntoVacio() {

        // Arrange
        Usuario usuario = new Usuario(
                10L,
                "Pedro",
                "pedro@email.com",
                10,
                "Gonzalez"
        );

        Post post = new Post(
                "Post sin categorías",
                "Contenido de prueba",
                usuario,
                Set.of()
        );

        post.setId(101L);

        // Act
        PostResponseDto response = mapper.toResponse(post);

        // Assert
        assertNotNull(response.getNombreCategorias());
        assertTrue(response.getNombreCategorias().isEmpty());
    }
}
