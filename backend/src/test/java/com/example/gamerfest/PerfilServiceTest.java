package com.example.gamerfest;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


class PerfilServiceTest {


    @Test
    void deberiaBuscarPerfilPorEmail() throws Exception {
        PerfilRepository repository = mock(PerfilRepository.class);
        PerfilService service = new PerfilService(repository);

        PerfilUsuario perfil = new PerfilUsuario(
                "usuario@example.com", "Usuario Test");

        when(repository.findByEmail("usuario@example.com"))
                .thenReturn(perfil);

        PerfilUsuario resultado =
                service.buscarPorEmail("usuario@example.com");

        assertSame(perfil, resultado);
        verify(repository).findByEmail("usuario@example.com");
    }


    @Test
    void deberiaActualizarPerfilConIdentificadorExistente() {
        var repository = mock(PerfilRepository.class);
        var service = new PerfilService(repository);

        var existente = new PerfilUsuario("usuario@test.cl", "Anterior");
        existente.setId(10L);

        var actualizado = new PerfilUsuario("usuario@test.cl", "Nuevo");

        when(repository.findByEmail("usuario@test.cl"))
                .thenReturn(existente);

        service.guardar(actualizado);

        assertEquals(Long.valueOf(10L), actualizado.getId());
        assertEquals("Nuevo", actualizado.getNombre());
        verify(repository).save(actualizado);
    }

}