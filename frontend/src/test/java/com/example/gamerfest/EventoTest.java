package com.example.gamerfest;

import java.time.LocalDate;
import java.time.LocalTime;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EventoTest {

    @Test
    void deberiaAlmacenarTodosLosCampos() {
        Evento evento = new Evento();
        LocalDate fecha = LocalDate.of(2026, 5, 1);
        LocalTime hora = LocalTime.of(18, 30);

        evento.setId(10L);
        evento.setNombre("Torneo Gamer");
        evento.setCategoria("Torneo");
        evento.setFecha(fecha);
        evento.setHora(hora);
        evento.setDireccion("Calle 1");
        evento.setDescripcion("Desc");
        evento.setOrganizador("Org");
        evento.setServicios("Wifi");
        evento.setExpositores("Invitado");
        evento.setDestacado(true);
        evento.setPublicadorEmail("dueno@test.com");
        evento.setVideojuego("LoL");
        evento.setPais("Chile");
        evento.setCiudad("Santiago");
        evento.setModalidad("ONLINE");

        assertEquals(10L, evento.getId());
        assertEquals("Torneo Gamer", evento.getNombre());
        assertEquals("Torneo", evento.getCategoria());
        assertEquals(fecha, evento.getFecha());
        assertEquals(hora, evento.getHora());
        assertEquals("Calle 1", evento.getDireccion());
        assertEquals("Desc", evento.getDescripcion());
        assertEquals("Org", evento.getOrganizador());
        assertEquals("Wifi", evento.getServicios());
        assertEquals("Invitado", evento.getExpositores());
        assertTrue(evento.isDestacado());
        assertEquals("dueno@test.com", evento.getPublicadorEmail());
        assertEquals("LoL", evento.getVideojuego());
        assertEquals("Chile", evento.getPais());
        assertEquals("Santiago", evento.getCiudad());
        assertEquals("ONLINE", evento.getModalidad());
    }
}
