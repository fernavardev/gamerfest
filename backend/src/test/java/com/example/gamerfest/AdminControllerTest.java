package com.example.gamerfest;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AdminControllerTest {

    @Test
    void deberiaCambiarRolYResponderSinContenido() throws Exception {
        UsuarioService service = mock(UsuarioService.class);
        AdminController controller = new AdminController(service, mock(EventoService.class));

        MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).build();

        Authentication admin = mock(Authentication.class);
        when(admin.getName()).thenReturn("admin");

        mvc.perform(patch("/api/admin/usuarios/1/rol")
                .principal(admin)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"rol\":\"ADMIN\"}"))
                .andExpect(status().isNoContent());

        verify(service).cambiarRol(1L, "ADMIN", "admin");
    }

    @Test
    void deberiaEliminarComentarioOfensivoYResponder204() throws Exception {
        EventoService eventos = mock(EventoService.class);

        AdminController controller = new AdminController(
                mock(UsuarioService.class), eventos);

        MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).build();

        mvc.perform(delete("/api/admin/eventos/1/comentarios/2"))
                .andExpect(status().isNoContent());

        verify(eventos).eliminarComentarioOfensivo(1L, 2L);
    }

    @Test
    void deberiaResponder404CuandoComentarioNoExiste() throws Exception {
        EventoService eventos = mock(EventoService.class);

        doThrow(new org.springframework.web.server.ResponseStatusException(
                org.springframework.http.HttpStatus.NOT_FOUND,
                "Comentario no encontrado"))
                .when(eventos).eliminarComentarioOfensivo(1L, 2L);

        AdminController controller = new AdminController(
                mock(UsuarioService.class), eventos);

        MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).build();

        mvc.perform(delete("/api/admin/eventos/1/comentarios/2"))
                .andExpect(status().isNotFound());

        verify(eventos).eliminarComentarioOfensivo(1L, 2L);
    }



    @Test
    void deberiaListarUsuariosComoAdministrador() {
        var usuarios = mock(UsuarioService.class);
        var eventos = mock(EventoService.class);
        var controller = new AdminController(usuarios, eventos);
        var auth = mock(
                org.springframework.security.core.Authentication.class);

        var resultado = java.util.List.of(
                new UsuarioResumen(1L, "usuario", "USER"));

        when(auth.getName()).thenReturn("admin");
        when(usuarios.listarUsuarios("admin")).thenReturn(resultado);

        org.junit.jupiter.api.Assertions.assertEquals(
                resultado, controller.listarUsuarios(auth));

        verify(usuarios).listarUsuarios("admin");
    }

}