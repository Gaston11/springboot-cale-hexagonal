package com.cale.demo.security;

import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;

import com.cale.demo.domain.Rol;
import com.cale.demo.domain.Usuario;
import com.cale.demo.infrastructure.adapter.in.security.JwtAuthenticationFilter;
import com.cale.demo.infrastructure.security.JwtService;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockFilterChain;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JwtAuthenticationFilterTest {

    @Mock
    private JwtService jwtService;

    @Mock
    private UsuarioRepositoryPort usuarioRepositoryPort;

    @InjectMocks
    private JwtAuthenticationFilter filter;

    @BeforeEach
    void limpiarContextoSeguridad() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void deberiaContinuarLaCadenaCuandoNoHayToken() throws Exception {

        MockHttpServletRequest request =
                new MockHttpServletRequest();

        MockHttpServletResponse response =
                new MockHttpServletResponse();

        MockFilterChain filterChain = new MockFilterChain();

        filter.doFilter(request, response, filterChain);

        assertNull(
                SecurityContextHolder.getContext().getAuthentication()
        );

        verifyNoInteractions(jwtService);
        verifyNoInteractions(usuarioRepositoryPort);
    }

    @Test
    void deberiaContinuarLaCadenaCuandoElTokenNoTieneBearer() throws Exception {

        MockHttpServletRequest request =
                new MockHttpServletRequest();

        request.addHeader("Authorization", "Basic abc123");

        MockHttpServletResponse response =
                new MockHttpServletResponse();

        MockFilterChain filterChain = new MockFilterChain();

        filter.doFilter(request, response, filterChain);

        assertNull(
                SecurityContextHolder.getContext().getAuthentication()
        );

        verifyNoInteractions(jwtService);
        verifyNoInteractions(usuarioRepositoryPort);
    }

    @Test
    void deberiaAutenticarUsuarioCuandoTokenEsValido() throws Exception {

        Usuario usuario = new Usuario(
                1L,
                "Pedro",
                "pedro@mail.com",
                10,
                "Gomez"
        );
        usuario.setRol(Rol.USER);

        when(jwtService.extraerEmail("tokenValido"))
                .thenReturn("pedro@mail.com");

        when(usuarioRepositoryPort.obtenerUsuarioPorMail("pedro@mail.com"))
                .thenReturn(Optional.of(usuario));

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer tokenValido");

        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain filterChain = new MockFilterChain();

        filter.doFilter(request, response, filterChain);

        var authentication =
                SecurityContextHolder.getContext().getAuthentication();

        assertNotNull(authentication);
        assertEquals("pedro@mail.com", authentication.getPrincipal());
        assertTrue(authentication.isAuthenticated());

        assertTrue(authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_USER")));

        verify(jwtService).extraerEmail("tokenValido");
        verify(usuarioRepositoryPort)
                .obtenerUsuarioPorMail("pedro@mail.com");
    }

    @Test
    void deberiaAsignarRolAdminCuandoUsuarioEsAdministrador() throws Exception {

        Usuario usuario = new Usuario(
                2L,
                "Carlos",
                "carlos@mail.com",
                10,
                "Lopez"
        );
        usuario.setRol(Rol.ADMIN);

        when(jwtService.extraerEmail("tokenAdmin"))
                .thenReturn("carlos@mail.com");

        when(usuarioRepositoryPort.obtenerUsuarioPorMail("carlos@mail.com"))
                .thenReturn(Optional.of(usuario));

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer tokenAdmin");

        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain filterChain = new MockFilterChain();

        filter.doFilter(request, response, filterChain);

        var authentication =
                SecurityContextHolder.getContext().getAuthentication();

        assertNotNull(authentication);
        assertEquals("carlos@mail.com", authentication.getPrincipal());

        assertTrue(authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN")));

        verify(jwtService).extraerEmail("tokenAdmin");
        verify(usuarioRepositoryPort)
                .obtenerUsuarioPorMail("carlos@mail.com");
    }

    @Test
    void deberiaRetornar401CuandoUsuarioNoExiste() throws Exception {

        when(jwtService.extraerEmail("tokenValido"))
                .thenReturn("desconocido@mail.com");

        when(usuarioRepositoryPort.obtenerUsuarioPorMail("desconocido@mail.com"))
                .thenReturn(Optional.empty());

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer tokenValido");

        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain filterChain = new MockFilterChain();

        filter.doFilter(request, response, filterChain);

        assertEquals(401, response.getStatus());
        assertTrue(response.getContentAsString()
                .contains("Usuario no encontrado"));

        assertNull(SecurityContextHolder.getContext().getAuthentication());

        verify(jwtService).extraerEmail("tokenValido");
        verify(usuarioRepositoryPort)
                .obtenerUsuarioPorMail("desconocido@mail.com");
    }

    @Test
    void deberiaRetornar401CuandoTokenEstaExpirado() throws Exception {

        when(jwtService.extraerEmail("tokenExpirado"))
                .thenThrow(new ExpiredJwtException(
                        null,
                        null,
                        "Token expirado"
                ));

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer tokenExpirado");

        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain filterChain = new MockFilterChain();

        filter.doFilter(request, response, filterChain);

        assertEquals(401, response.getStatus());
        assertTrue(response.getContentAsString().contains("Token expirado"));
        assertNull(SecurityContextHolder.getContext().getAuthentication());

        verify(jwtService).extraerEmail("tokenExpirado");
        verifyNoInteractions(usuarioRepositoryPort);
    }

    @Test
    void deberiaRetornar401CuandoTokenEsInvalido() throws Exception {

        when(jwtService.extraerEmail("tokenInvalido"))
                .thenThrow(new JwtException("Token inválido"));

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer tokenInvalido");

        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain filterChain = new MockFilterChain();

        filter.doFilter(request, response, filterChain);

        assertEquals(401, response.getStatus());
        assertTrue(response.getContentAsString().contains("Token inválido"));
        assertNull(SecurityContextHolder.getContext().getAuthentication());

        verify(jwtService).extraerEmail("tokenInvalido");
        verifyNoInteractions(usuarioRepositoryPort);
    }

    @Test
    void noDeberiaReemplazarUnaAutenticacionExistente() throws Exception {

        var autenticacionExistente =
                new UsernamePasswordAuthenticationToken(
                        "admin@mail.com",
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))
                );

        SecurityContextHolder.getContext()
                .setAuthentication(autenticacionExistente);

        when(jwtService.extraerEmail("tokenValido"))
                .thenReturn("pedro@mail.com");

        Usuario usuario = new Usuario(
                1L, "Pedro", "pedro@mail.com", 10, "apellido"
        );
        usuario.setRol(Rol.USER);

        when(usuarioRepositoryPort.obtenerUsuarioPorMail("pedro@mail.com"))
                .thenReturn(Optional.of(usuario));

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer tokenValido");

        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, new MockFilterChain());

        assertSame(
                autenticacionExistente,
                SecurityContextHolder.getContext().getAuthentication()
        );

        assertEquals(
                "admin@mail.com",
                SecurityContextHolder.getContext().getAuthentication().getPrincipal()
        );
    }
}