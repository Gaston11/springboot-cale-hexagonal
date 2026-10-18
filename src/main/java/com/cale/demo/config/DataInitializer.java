package com.cale.demo.config;

import com.cale.demo.domain.*;
import com.cale.demo.domain.Post;
import com.cale.demo.repositories.CategoriaRepository;
import com.cale.demo.repositories.ComentarioRepository;
import com.cale.demo.repositories.PostRepository;
import com.cale.demo.repositories.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.HashSet;

@Profile("!prod")
@Configuration
public class DataInitializer {
    /*

    @Bean
    CommandLineRunner initData(
            UsuarioRepository usuarioRepository,
            CategoriaRepository categoriaRepository,
            PostRepository postRepository,
            ComentarioRepository comentarioRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            // Usuario demo
            Usuario usuario = usuarioRepository
                    .findByEmail("demo@cale.com")
                    .orElseGet(() -> {
                        Usuario nuevoUsuario = new Usuario();

                        nuevoUsuario.setNombre("Usuario");
                        nuevoUsuario.setApellido("Demo");
                        nuevoUsuario.setEmail("demo@cale.com");
                        nuevoUsuario.setPassword(passwordEncoder.encode("demo1234"));
                        nuevoUsuario.setPrioridad(10);
                        nuevoUsuario.setRol(Rol.USER);

                        return usuarioRepository.save(nuevoUsuario);
                    });

            // Categoría demo
            Categoria categoria = categoriaRepository.findAll()
                    .stream()
                    .filter(c -> c.getNombre().equals("Tecnología"))
                    .findFirst()
                    .orElseGet(() -> {
                        Categoria nuevaCategoria = new Categoria();
                        nuevaCategoria.setNombre("Tecnología");

                        return categoriaRepository.save(nuevaCategoria);
                    });

            // Post demo
            Post post = postRepository.findAll()
                    .stream()
                    .filter(p -> p.getTitulo().equals("Mi primer post"))
                    .findFirst()
                    .orElseGet(() -> {
                        Post nuevoPost = new Post();

                        nuevoPost.setTitulo("Mi primer post");
                        nuevoPost.setDescripcion(
                                "Este es un post de demostración creado automáticamente por Docker."
                        );
                        nuevoPost.setUsuario(usuario);

                        HashSet<Categoria> categorias = new HashSet<>();
                        categorias.add(categoria);
                        nuevoPost.setCategorias(categorias);

                        return postRepository.save(nuevoPost);
                    });

            // Comentario demo
            boolean comentarioExiste = comentarioRepository.findByPostId(post.getId())
                    .stream()
                    .anyMatch(c ->
                            c.getComentario().equals(
                                    "Este es un comentario de demostración."
                            )
                    );

            if (!comentarioExiste) {
                Comentario comentario = new Comentario();

                comentario.setComentario(
                        "Este es un comentario de demostración."
                );
                comentario.setUsuario(usuario);
                comentario.setPost(post);

                comentarioRepository.save(comentario);
            }
        };
    }

     */
}
