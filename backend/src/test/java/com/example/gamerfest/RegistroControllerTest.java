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

class RegistroControllerTest {

    @Test
    void deberiaRegistrarUsuarioCorrectamente() throws Exception {
        UsuarioRepository repository = mock(UsuarioRepository.class);
        PasswordEncoder encoder = mock(PasswordEncoder.class);
        PerfilService perfilService = mock(PerfilService.class);

        RegistroController controller = new RegistroController(
                repository, encoder, perfilService);

        MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).build();

        when(repository.findByUsername("nuevo@example.com"))
                .thenReturn(Optional.empty());
        when(encoder.encode("password-test")).thenReturn("hash-test");

        mvc.perform(post("/registro")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"nombre\":\"Nuevo Usuario\","
                        + "\"email\":\"nuevo@example.com\","
                        + "\"password\":\"password-test\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.mensaje")
                        .value("Usuario registrado correctamente"));

        verify(repository).save(any(Usuario.class));
        verify(perfilService).guardar(any(PerfilUsuario.class));
    }


    @Test
    void deberiaRechazarCorreoAusenteOInvalido() {
        var repository = mock(UsuarioRepository.class);
        var encoder = mock(PasswordEncoder.class);
        var perfiles = mock(PerfilService.class);
        var controller = new RegistroController(repository, encoder, perfiles);

        var ausente = controller.registrarUsuario(
                java.util.Map.of("nombre", "Usuario", "password", "test"));

        var invalido = controller.registrarUsuario(
                java.util.Map.of("email", "correo-invalido",
                        "nombre", "Usuario", "password", "test"));

        org.junit.jupiter.api.Assertions.assertEquals(
                400, ausente.getStatusCode().value());
        org.junit.jupiter.api.Assertions.assertEquals(
                400, invalido.getStatusCode().value());

        verifyNoInteractions(repository, encoder, perfiles);
    }

    @Test
    void deberiaRechazarCorreoYaRegistrado() {
        var repository = mock(UsuarioRepository.class);
        var encoder = mock(PasswordEncoder.class);
        var perfiles = mock(PerfilService.class);
        var controller = new RegistroController(repository, encoder, perfiles);

        when(repository.findByUsername("usuario@test.cl"))
                .thenReturn(Optional.of(
                        new Usuario("usuario@test.cl", "hash", "USER")));

        var respuesta = controller.registrarUsuario(
                java.util.Map.of("email", "usuario@test.cl",
                        "nombre", "Usuario", "password", "test"));

        org.junit.jupiter.api.Assertions.assertEquals(
                409, respuesta.getStatusCode().value());

        verify(repository, never()).save(any(Usuario.class));
        verifyNoInteractions(encoder, perfiles);
    }

}