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

class PerfilControllerTest {

    @Test
    void deberiaRetornarPerfilDelUsuarioAutenticado() throws Exception {
        PerfilService service = mock(PerfilService.class);

        PerfilController controller = new PerfilController(
                service, mock(AlmacenamientoService.class));

        MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).build();

        Authentication usuario = mock(Authentication.class);
        when(usuario.getName()).thenReturn("usuario@example.com");

        PerfilUsuario perfil = new PerfilUsuario(
                "usuario@example.com", "Usuario Test");

        when(service.buscarPorEmail("usuario@example.com"))
                .thenReturn(perfil);

        mvc.perform(get("/api/perfil").principal(usuario))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("usuario@example.com"))
                .andExpect(jsonPath("$.nombre").value("Usuario Test"));
    }

    @Test
    void deberiaResponder404CuandoPerfilNoExiste() throws Exception {
        PerfilService service = mock(PerfilService.class);

        PerfilController controller = new PerfilController(
                service, mock(AlmacenamientoService.class));

        MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).build();

        Authentication usuario = mock(Authentication.class);
        when(usuario.getName()).thenReturn("usuario@test.cl");

        mvc.perform(get("/api/perfil").principal(usuario))
                .andExpect(status().isNotFound());

        mvc.perform(multipart("/api/perfil")
                .param("nombre", "Usuario")
                .param("nombreUsuario", "gamer")
                .principal(usuario))
                .andExpect(status().isNotFound());

        verify(service, never()).guardar(any());
    }

    @Test
    void deberiaActualizarPerfilSinAvatar() throws Exception {
        PerfilService service = mock(PerfilService.class);
        AlmacenamientoService archivos = mock(AlmacenamientoService.class);

        PerfilController controller = new PerfilController(service, archivos);

        MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).build();

        Authentication usuario = mock(Authentication.class);
        when(usuario.getName()).thenReturn("usuario@test.cl");

        PerfilUsuario perfil = new PerfilUsuario(
                "usuario@test.cl", "Usuario");

        when(service.buscarPorEmail("usuario@test.cl"))
                .thenReturn(perfil);

        mvc.perform(multipart("/api/perfil")
                .param("nombre", "Nuevo Nombre")
                .param("nombreUsuario", "gamer")
                .principal(usuario))
                .andExpect(status().isOk());

        org.junit.jupiter.api.Assertions.assertEquals(
                "Nuevo Nombre", perfil.getNombre());

        org.junit.jupiter.api.Assertions.assertEquals(
                "", perfil.getJuegosFavoritos());

        verify(service).guardar(perfil);
        verifyNoInteractions(archivos);
    }

    @Test
    void deberiaActualizarPerfilConAvatar() throws Exception {
        PerfilService service = mock(PerfilService.class);
        AlmacenamientoService archivos = mock(AlmacenamientoService.class);

        PerfilController controller = new PerfilController(service, archivos);

        MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).build();

        Authentication usuario = mock(Authentication.class);
        when(usuario.getName()).thenReturn("usuario@test.cl");

        PerfilUsuario perfil = new PerfilUsuario(
                "usuario@test.cl", "Usuario");

        when(service.buscarPorEmail("usuario@test.cl"))
                .thenReturn(perfil);

        when(archivos.guardarImagen(any()))
                .thenReturn(new AlmacenamientoService.ArchivoGuardado(
                        "/uploads/avatar.png", "image/png"));

        var avatar = new org.springframework.mock.web.MockMultipartFile(
                "avatar", "avatar.png", "image/png", new byte[]{1, 2, 3});

        mvc.perform(multipart("/api/perfil")
                .file(avatar)
                .param("nombre", "Nuevo Nombre")
                .param("nombreUsuario", "gamer")
                .param("juegosFavoritos", "Valorant")
                .param("notificaciones", "true")
                .principal(usuario))
                .andExpect(status().isOk());

        org.junit.jupiter.api.Assertions.assertEquals(
                "/uploads/avatar.png", perfil.getAvatar());

        org.junit.jupiter.api.Assertions.assertEquals(
                "Valorant", perfil.getJuegosFavoritos());

        verify(archivos).guardarImagen(any());
        verify(service).guardar(perfil);
    }

    @Test
    void deberiaIgnorarAvatarVacio() throws Exception {
        PerfilService service = mock(PerfilService.class);
        AlmacenamientoService archivos = mock(AlmacenamientoService.class);

        PerfilController controller = new PerfilController(service, archivos);

        MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).build();

        Authentication usuario = mock(Authentication.class);
        when(usuario.getName()).thenReturn("usuario@test.cl");

        PerfilUsuario perfil = new PerfilUsuario(
                "usuario@test.cl", "Usuario");

        when(service.buscarPorEmail("usuario@test.cl"))
                .thenReturn(perfil);

        var avatar = new org.springframework.mock.web.MockMultipartFile(
                "avatar", "avatar.png", "image/png", new byte[0]);

        mvc.perform(multipart("/api/perfil")
                .file(avatar)
                .param("nombre", "Usuario")
                .param("nombreUsuario", "gamer")
                .principal(usuario))
                .andExpect(status().isOk());

        verify(service).guardar(perfil);
        verifyNoInteractions(archivos);
    }

}