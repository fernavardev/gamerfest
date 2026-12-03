package com.example.gamerfest;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Optional;

class UsuarioServiceTest {


    @Test
    void deberiaCambiarRolDeUsuario() throws Exception {
        UsuarioRepository repository = mock(UsuarioRepository.class);
        UsuarioService service = new UsuarioService(repository);

        Usuario usuario = new Usuario("usuario", "hash-test", "USER");

        when(repository.findById(1L)).thenReturn(Optional.of(usuario));

        service.cambiarRol(1L, "ADMIN", "admin");

        assertEquals("ADMIN", usuario.getRol());
        verify(repository).save(usuario);
    }

    @Test
    void deberiaListarUsuariosExceptoUsuarioActual() {
        UsuarioRepository repository = mock(UsuarioRepository.class);
        UsuarioService service = new UsuarioService(repository);

        Usuario admin = new Usuario("admin", "hash", "ADMIN");
        Usuario usuario = new Usuario("usuario", "hash", "USER");

        when(repository.findAll())
                .thenReturn(java.util.List.of(admin, usuario));

        var resultado = service.listarUsuarios("admin");

        assertEquals(1, resultado.size());
        assertEquals(
                new UsuarioResumen(usuario.getId(), "usuario", "USER"),
                resultado.get(0));
    }

    @Test
    void deberiaRechazarRolesInvalidos() {
        UsuarioRepository repository = mock(UsuarioRepository.class);
        UsuarioService service = new UsuarioService(repository);

        for (String rol : new String[]{"SUPERADMIN", "", null}) {
            var error = assertThrows(
                    org.springframework.web.server.ResponseStatusException.class,
                    () -> service.cambiarRol(1L, rol, "admin"));

            assertEquals(org.springframework.http.HttpStatus.BAD_REQUEST,
                    error.getStatusCode());
        }

        verifyNoInteractions(repository);
    }

    @Test
    void deberiaRechazarCambioDeRolDeUsuarioInexistente() {
        UsuarioRepository repository = mock(UsuarioRepository.class);
        UsuarioService service = new UsuarioService(repository);

        when(repository.findById(1L)).thenReturn(Optional.empty());

        var error = assertThrows(
                org.springframework.web.server.ResponseStatusException.class,
                () -> service.cambiarRol(1L, "ADMIN", "admin"));

        assertEquals(org.springframework.http.HttpStatus.NOT_FOUND,
                error.getStatusCode());

        verify(repository, never()).save(any());
    }

    @Test
    void deberiaImpedirModificarElRolPropio() {
        UsuarioRepository repository = mock(UsuarioRepository.class);
        UsuarioService service = new UsuarioService(repository);

        Usuario admin = new Usuario("admin", "hash", "ADMIN");

        when(repository.findById(1L)).thenReturn(Optional.of(admin));

        var error = assertThrows(
                org.springframework.web.server.ResponseStatusException.class,
                () -> service.cambiarRol(1L, "USER", "admin"));

        assertEquals(org.springframework.http.HttpStatus.FORBIDDEN,
                error.getStatusCode());

        assertEquals("ADMIN", admin.getRol());
        verify(repository, never()).save(any());
    }

    @Test
    void deberiaCambiarRolDeAdminAUsuario() {
        UsuarioRepository repository = mock(UsuarioRepository.class);
        UsuarioService service = new UsuarioService(repository);

        Usuario usuario = new Usuario("otro-admin", "hash", "ADMIN");

        when(repository.findById(1L)).thenReturn(Optional.of(usuario));

        service.cambiarRol(1L, "USER", "admin");

        assertEquals("USER", usuario.getRol());
        verify(repository).save(usuario);
    }

}