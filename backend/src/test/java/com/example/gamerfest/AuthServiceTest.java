package com.example.gamerfest;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Optional;
import org.springframework.security.crypto.password.PasswordEncoder;

class AuthServiceTest {


    @Test
    void deberiaAutenticarUsuarioConCredencialesValidas() throws Exception {
        UsuarioRepository repository = mock(UsuarioRepository.class);
        PasswordEncoder encoder = mock(PasswordEncoder.class);
        AuthService service = new AuthService(repository, encoder);

        Usuario usuario = new Usuario("usuario", "hash-test", "USER");

        when(repository.findByUsername("usuario"))
                .thenReturn(Optional.of(usuario));
        when(encoder.matches("password-test", "hash-test"))
                .thenReturn(true);

        Usuario resultado = service.autenticar("usuario", "password-test");

        assertSame(usuario, resultado);
    }


    @Test
    void deberiaRechazarCredencialesAusentes() {
        var repository = mock(UsuarioRepository.class);
        var encoder = mock(PasswordEncoder.class);
        var service = new AuthService(repository, encoder);

        assertNull(service.autenticar(null, "password"));
        assertNull(service.autenticar("usuario", null));

        verifyNoInteractions(repository, encoder);
    }

    @Test
    void deberiaRechazarUsuarioInexistente() {
        var repository = mock(UsuarioRepository.class);
        var encoder = mock(PasswordEncoder.class);
        var service = new AuthService(repository, encoder);

        when(repository.findByUsername("desconocido"))
                .thenReturn(Optional.empty());

        assertNull(service.autenticar("desconocido", "password"));

        verifyNoInteractions(encoder);
    }

    @Test
    void deberiaRechazarPasswordIncorrecta() {
        var repository = mock(UsuarioRepository.class);
        var encoder = mock(PasswordEncoder.class);
        var service = new AuthService(repository, encoder);

        var usuario = new Usuario("usuario", "hash", "USER");

        when(repository.findByUsername("usuario"))
                .thenReturn(Optional.of(usuario));
        when(encoder.matches("incorrecta", "hash")).thenReturn(false);

        assertNull(service.autenticar("usuario", "incorrecta"));
        verify(encoder).matches("incorrecta", "hash");
    }

}