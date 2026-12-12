package com.example.gamerfest;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class EventoTest {

    @Test
    void deberiaAlmacenarNombreYCategoria() {
        Evento evento = new Evento();

        evento.setNombre("GamerFest");
        evento.setCategoria("Torneo");

        assertEquals("GamerFest", evento.getNombre());
        assertEquals("Torneo", evento.getCategoria());
    }


    @Test
    void deberiaAlmacenarDetallesDelEvento() {
        Evento evento = new Evento();
        var fecha = java.time.LocalDate.of(2026, 12, 20);
        var hora = java.time.LocalTime.of(15, 30);

        evento.setFecha(fecha);
        evento.setHora(hora);
        evento.setDireccion("Av. Principal 123");
        evento.setDescripcion("Torneo de videojuegos");
        evento.setOrganizador("GamerFest");
        evento.setServicios("Internet");
        evento.setExpositores("Estudio Gamer");
        evento.setDestacado(true);
        evento.setVideojuego("Minecraft");
        evento.setPais("Chile");
        evento.setCiudad("Santiago");
        evento.setModalidad(Modalidad.PRESENCIAL);

        assertEquals(fecha, evento.getFecha());
        assertEquals(hora, evento.getHora());
        assertEquals("Av. Principal 123", evento.getDireccion());
        assertEquals("Torneo de videojuegos", evento.getDescripcion());
        assertEquals("GamerFest", evento.getOrganizador());
        assertEquals("Internet", evento.getServicios());
        assertEquals("Estudio Gamer", evento.getExpositores());
        assertEquals(true, evento.isDestacado());
        assertEquals("Minecraft", evento.getVideojuego());
        assertEquals("Chile", evento.getPais());
        assertEquals("Santiago", evento.getCiudad());
        assertEquals(Modalidad.PRESENCIAL, evento.getModalidad());
    }

}