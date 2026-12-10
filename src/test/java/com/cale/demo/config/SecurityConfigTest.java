
package com.cale.demo.config;

import com.cale.demo.application.port.out.usuario.UsuarioRepositoryPort;
import com.cale.demo.infrastructure.adapter.in.web.rateLimit.RateLimitService;
import com.cale.demo.infrastructure.security.JwtService;
import com.cale.demo.infrastructure.security.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.jpa.mapping.JpaMetamodelMappingContext;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = TestController.class)
@AutoConfigureMockMvc(addFilters = true)
@Import(SecurityConfig.class)
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean(name = "jpaMappingContext")
    private JpaMetamodelMappingContext jpaMappingContext;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UsuarioRepositoryPort usuarioRepositoryPort;

    @MockitoBean
    private RateLimitService rateLimitService;

    @Test
    @WithMockUser(roles = "USER")
    void usuarioUserNoPuedeAccederAAdmin() throws Exception {
        mockMvc.perform(get("/admin/test"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void usuarioAdminPuedeAccederAAdmin() throws Exception {
        mockMvc.perform(get("/admin/test"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "USER")
    void usuarioUserPuedeAccederAPost() throws Exception {
        mockMvc.perform(get("/post/test"))
                .andExpect(status().isOk());
    }

    @Test
    void usuarioSinAutenticacionNoPuedeAccederAPost() throws Exception {
        mockMvc.perform(get("/post/test"))
                .andExpect(status().isForbidden());
    }

    @Test
    void usuarioSinAutenticacionPuedeAccederAAuth() throws Exception {
        mockMvc.perform(get("/auth/test"))
                .andExpect(status().isOk());
    }
}
