package com.example.gamerfest;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PerfilUsuarioTest {

    @Test
    void deberiaInicializarDatosYPreferenciasDelPerfil() {
        PerfilUsuario perfil = new PerfilUsuario(
                "usuario@example.com", "Usuario Test");

        assertEquals("usuario@example.com", perfil.getEmail());
        assertEquals("Usuario Test", perfil.getNombre());
        assertEquals("Usuario Test", perfil.getNombreUsuario());
        assertEquals("", perfil.getAvatar());
        assertEquals("", perfil.getJuegosFavoritos());
        assertTrue(perfil.isNotificaciones());
    }

    @Test
    void deberiaPermitirConstructorVacioYSetters() {
        PerfilUsuario perfil = new PerfilUsuario();

        perfil.setId(8L);
        perfil.setEmail("ana@test.com");
        perfil.setNombre("Ana");
        perfil.setNombreUsuario("ana");
        perfil.setAvatar("/avatars/ana.png");
        perfil.setJuegosFavoritos("LoL");
        perfil.setNotificaciones(false);

        assertEquals(8L, perfil.getId());
        assertEquals("ana@test.com", perfil.getEmail());
        assertEquals("Ana", perfil.getNombre());
        assertEquals("ana", perfil.getNombreUsuario());
        assertEquals("/avatars/ana.png", perfil.getAvatar());
        assertEquals("LoL", perfil.getJuegosFavoritos());
        assertFalse(perfil.isNotificaciones());
    }
}
