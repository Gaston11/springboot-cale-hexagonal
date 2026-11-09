package com.cale.demo.services;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
public class CurrentUserServiceTest {
    /*
    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtService jwtService;

    @InjectMocks
    private CurrentUserService currentUserService;

    @Test
    void retornaUsuarioAutenticado(){
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setEmail("email@email.com");
        usuario.setNombre("nombre");
        usuario.setRol(Rol.USER);

        Authentication authentication = mock(Authentication.class);
        when(authentication.getName()).thenReturn("email@email.com");

        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);

        SecurityContextHolder.setContext(securityContext);

        when(usuarioRepository.findByEmail("email@email.com")).thenReturn(Optional.of(usuario));

        Usuario usuarioAutenticado = currentUserService.getCurrentUser();

        Assertions.assertNotNull(usuarioAutenticado);
        Assertions.assertEquals(usuarioAutenticado.getEmail(), usuario.getEmail());
        Assertions.assertEquals(usuarioAutenticado.getNombre(), usuario.getNombre());
        Assertions.assertEquals(usuarioAutenticado.getRol(), usuario.getRol());
    }

    @Test
    void lanzaExcepcionSiNoHayUsuarioAutenticado(){

        Authentication authentication = mock(Authentication.class);
        when(authentication.getName()).thenReturn(null);

        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);

        SecurityContextHolder.setContext(securityContext);

        when(usuarioRepository.findByEmail(any())).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class,
                () -> currentUserService.getCurrentUser());
    }

     */
}
