package com.example.gamerfest;

import java.util.List;

import jakarta.servlet.http.HttpSession;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AdminControllerTest {

    private BackendApiClient client;
    private MockMvc mvc;

    private InternalResourceViewResolver viewResolver() {
        InternalResourceViewResolver resolver =
                new InternalResourceViewResolver();
        resolver.setPrefix("/templates/");
        resolver.setSuffix(".html");
        return resolver;
    }

    @BeforeEach
    void setUp() {
        client = mock(BackendApiClient.class);
        mvc = MockMvcBuilders.standaloneSetup(new AdminController(client))
                .setViewResolvers(viewResolver())
                .build();
    }

    @Test
    void deberiaMostrarUsuariosEnPanelAdministrativo() throws Exception {
        List<UsuarioResumen> usuarios = List.of(
                new UsuarioResumen(1L, "usuario", "USER"));

        when(client.listarUsuarios(any(HttpSession.class)))
                .thenReturn(usuarios);

        mvc.perform(get("/admin"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin"))
                .andExpect(model().attribute("usuarios", usuarios));

        verify(client).listarUsuarios(any(HttpSession.class));
    }

    @Test
    void deberiaPropagarErrorAlListarUsuarios() throws Exception {
        when(client.listarUsuarios(any(HttpSession.class)))
                .thenThrow(HttpClientErrorException.create(
                        HttpStatus.FORBIDDEN,
                        "Forbidden",
                        HttpHeaders.EMPTY,
                        null,
                        null));

        mvc.perform(get("/admin"))
                .andExpect(status().isForbidden());
    }

    @Test
    void deberiaCambiarRolYRedirigir() throws Exception {
        mvc.perform(post("/admin/usuarios/1/rol").param("rol", "ADMIN"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin"));

        verify(client).cambiarRol(any(HttpSession.class), eq(1L), eq("ADMIN"));
    }

    @Test
    void deberiaPropagarErrorAlCambiarRol() throws Exception {
        doThrow(HttpClientErrorException.create(
                        HttpStatus.BAD_REQUEST,
                        "Bad Request",
                        HttpHeaders.EMPTY,
                        null,
                        null))
                .when(client)
                .cambiarRol(any(HttpSession.class), eq(1L), eq("ADMIN"));

        mvc.perform(post("/admin/usuarios/1/rol").param("rol", "ADMIN"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deberiaEliminarComentarioOfensivoYRedirigir() throws Exception {
        mvc.perform(post(
                        "/admin/eventos/1/comentarios/2/eliminar"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/eventos/1"))
                .andExpect(flash().attribute(
                        "mensaje", "Comentario eliminado."));

        verify(client).eliminarComentarioOfensivo(
                any(HttpSession.class), eq(1L), eq(2L));
    }

    @Test
    void deberiaPropagarErrorAlEliminarComentarioOfensivo() throws Exception {
        doThrow(HttpClientErrorException.create(
                        HttpStatus.NOT_FOUND,
                        "Not Found",
                        HttpHeaders.EMPTY,
                        null,
                        null))
                .when(client)
                .eliminarComentarioOfensivo(
                        any(HttpSession.class), eq(1L), eq(2L));

        mvc.perform(post(
                        "/admin/eventos/1/comentarios/2/eliminar"))
                .andExpect(status().isNotFound());
    }
}
