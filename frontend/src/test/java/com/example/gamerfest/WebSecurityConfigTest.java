package com.example.gamerfest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class WebSecurityConfigTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private BackendApiClient backendApiClient;

    @Test
    @WithMockUser(username = "usuario", roles = "USER")
    void deberiaDenegarAccesoAdministrativoAUsuarioNormal() throws Exception {
        mvc.perform(get("/admin"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "usuario", roles = "USER")
    void deberiaDenegarModeracionDeComentariosAUsuarioNormal() throws Exception {
        mvc.perform(post("/admin/eventos/1/comentarios/2/eliminar")
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void deberiaPermitirAccesoAdministrativoAAdmin() throws Exception {
        when(backendApiClient.listarUsuarios(any())).thenReturn(java.util.List.of());

        mvc.perform(get("/admin"))
                .andExpect(status().isOk());
    }

    @Test
    void deberiaPermitirRutasPublicasSinAutenticacion() throws Exception {
        when(backendApiClient.listarEventos()).thenReturn(java.util.List.of());
        when(backendApiClient.listarEventos(
                any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(java.util.List.of());

        mvc.perform(get("/")).andExpect(status().isOk());
        mvc.perform(get("/home")).andExpect(status().isOk());
        mvc.perform(get("/login")).andExpect(status().isOk());
        mvc.perform(get("/registro")).andExpect(status().isOk());
        mvc.perform(get("/eventos")).andExpect(status().isOk());
        mvc.perform(get("/css/styles.css")).andExpect(status().isOk());
    }

    @Test
    void deberiaExigirAutenticacionEnRutasPrivadas() throws Exception {
        mvc.perform(get("/perfil"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        mvc.perform(get("/mis-eventos"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void deberiaRedirigirAdminAlPanelTrasLogin() throws Exception {
        when(backendApiClient.login("admin", "clave"))
                .thenReturn(new LoginResponse("token-admin", "ADMIN"));

        mvc.perform(post("/login")
                        .with(csrf())
                        .param("username", "admin")
                        .param("password", "clave"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin"));
    }

    @Test
    void deberiaRedirigirUsuarioAHomeTrasLogin() throws Exception {
        when(backendApiClient.login("usuario", "clave"))
                .thenReturn(new LoginResponse("token-user", "USER"));

        mvc.perform(post("/login")
                        .with(csrf())
                        .param("username", "usuario")
                        .param("password", "clave"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/home"));
    }

    @Test
    void deberiaRedirigirALoginConErrorSiCredencialesFallan() throws Exception {
        when(backendApiClient.login(eq("usuario"), eq("mala")))
                .thenThrow(new org.springframework.web.client.RestClientResponseException(
                        "unauthorized",
                        401,
                        "Unauthorized",
                        HttpHeaders.EMPTY,
                        null,
                        null));

        mvc.perform(post("/login")
                        .with(csrf())
                        .param("username", "usuario")
                        .param("password", "mala"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error"));
    }

    @Test
    @WithMockUser(username = "usuario", roles = "USER")
    void deberiaCerrarSesionYRedirigirALogin() throws Exception {
        mvc.perform(post("/logout").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?logout"));
    }

    @Test
    void deberiaExponerCabecerasDeSeguridad() throws Exception {
        mvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(header().string(
                        "Content-Security-Policy",
                        containsString("default-src 'self'")))
                .andExpect(header().string("X-Frame-Options", "DENY"));
    }
}
