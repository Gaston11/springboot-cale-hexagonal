package com.cale.demo.infrastructure.adapter.in.web;

import com.cale.demo.application.port.in.auth.LoginUseCase;
import com.cale.demo.application.port.in.auth.RegistrarUsuarioCommand;
import com.cale.demo.application.port.in.auth.RegistrarUsuarioUseCase;
import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.application.port.in.auth.LoginCommand;
import com.cale.demo.domain.Usuario;
import com.cale.demo.application.excepciones.CredencialesInvalidasException;
import com.cale.demo.infrastructure.adapter.in.web.exception.GlobalExceptionHandler;
import com.cale.demo.application.excepciones.RecursoYaExisteException;
import com.cale.demo.infrastructure.adapter.in.web.rateLimit.RateLimitService;
import com.cale.demo.infrastructure.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.data.jpa.mapping.JpaMetamodelMappingContext;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;


import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RegistrarUsuarioUseCase registrarUsuarioUseCase;

    @MockitoBean
    private LoginUseCase loginUseCase;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UsuarioRepositoryPort usuarioRepositoryPort;

    @MockitoBean(name = "jpaMappingContext")
    private JpaMetamodelMappingContext jpaMappingContext;

    @MockitoBean
    private RateLimitService rateLimitService;

    @Test
    void registerDevuelve200() throws Exception {

        Usuario usuario = new Usuario(
                1L,
                "Cale",
                "prueba@test.com",
                10,
                "Cale"
        );

        when(registrarUsuarioUseCase.register(
                any(RegistrarUsuarioCommand.class)
        )).thenReturn(usuario);

        MockHttpServletRequestBuilder request = post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                {
                    "nombre": "Cale",
                    "apellido": "Cale",
                    "email": "prueba@test.com",
                    "password": "123456"
                }
                """);

        mockMvc.perform(request)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre").value("Cale"));

        verify(registrarUsuarioUseCase)
                .register(any(RegistrarUsuarioCommand.class));
    }

    @Test
    void registerDevuelve400SiEmailEsInvalido() throws Exception {

        MockHttpServletRequestBuilder request = post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
            {
                "nombre": "Cale",
                "apellido": "Cale",
                "email": "email-invalido",
                "password": "123456"
            }
            """);

        mockMvc.perform(request)
                .andExpect(status().isBadRequest());
    }

    @Test
    void registerDevuelve400SiFaltanCampos() throws Exception {

        MockHttpServletRequestBuilder request = post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
            {
                "nombre": "Cale"
            }
            """);

        mockMvc.perform(request)
                .andExpect(status().isBadRequest());
    }

    @Test
    void loginDevuelveToken() throws Exception {

        when(loginUseCase.login(any(LoginCommand.class)))
                .thenReturn("token-de-prueba");

        MockHttpServletRequestBuilder request = post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
            {
                "email": "prueba@test.com",
                "password": "123456"
            }
            """);

        mockMvc.perform(request)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("token-de-prueba"));

        verify(loginUseCase)
                .login(any(LoginCommand.class));
    }

    @Test
    void loginDevuelve400SiEmailEstaVacio() throws Exception {

        MockHttpServletRequestBuilder request = post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
            {
                "email": "",
                "password": "123456"
            }
            """);

        mockMvc.perform(request)
                .andExpect(status().isBadRequest());
    }

    @Test
    void loginDevuelve400SiPasswordEstaVacio() throws Exception {

        MockHttpServletRequestBuilder request = post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
            {
                "email": "prueba@test.com",
                "password": ""
            }
            """);

        mockMvc.perform(request)
                .andExpect(status().isBadRequest());
    }

    @Test
    void loginDevuelve400SiEmailEsInvalido() throws Exception {

        MockHttpServletRequestBuilder request = post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
            {
                "email": "email-invalido",
                "password": "123456"
            }
            """);

        mockMvc.perform(request)
                .andExpect(status().isBadRequest());
    }

    @Test
    void registerDevuelve409SiEmailYaExiste() throws Exception {

        when(registrarUsuarioUseCase.register(
                any(RegistrarUsuarioCommand.class)
        )).thenThrow(new RecursoYaExisteException("El email ya está registrado"));

        MockHttpServletRequestBuilder request = post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
            {
                "nombre": "Cale",
                "apellido": "Cale",
                "email": "prueba@test.com",
                "password": "123456"
            }
            """);

        mockMvc.perform(request)
                .andExpect(status().isConflict());
    }

    @Test
    void loginDevuelve401SiCredencialesSonInvalidas() throws Exception {

        when(loginUseCase.login(any(LoginCommand.class)))
                .thenThrow(new CredencialesInvalidasException("Credenciales inválidas"));

        MockHttpServletRequestBuilder request = post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
            {
                "email": "prueba@test.com",
                "password": "incorrecta"
            }
            """);

        mockMvc.perform(request)
                .andExpect(status().isUnauthorized());
    }
}