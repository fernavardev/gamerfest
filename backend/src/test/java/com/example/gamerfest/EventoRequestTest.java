package com.example.gamerfest;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class EventoRequestTest {

    @Test
    void deberiaAlmacenarNombreYModalidad() {
        EventoRequest request = new EventoRequest();

        request.setNombre("Torneo Gamer");
        request.setModalidad(Modalidad.ONLINE);

        assertEquals("Torneo Gamer", request.getNombre());
        assertEquals(Modalidad.ONLINE, request.getModalidad());
    }


    @Test
    void deberiaAlmacenarDetallesDeLaSolicitud() {
        EventoRequest request = new EventoRequest();
        var fecha = java.time.LocalDate.of(2026, 12, 20);
        var hora = java.time.LocalTime.of(16, 0);

        request.setCategoria("Torneo");
        request.setFecha(fecha);
        request.setHora(hora);
        request.setDireccion("Av. Principal 123");
        request.setDescripcion("Competencia gamer");
        request.setOrganizador("GamerFest");
        request.setServicios("Internet");
        request.setExpositores("Estudio Gamer");
        request.setDestacado(true);
        request.setVideojuego("Minecraft");
        request.setPais("Chile");
        request.setCiudad("Santiago");

        assertEquals("Torneo", request.getCategoria());
        assertEquals(fecha, request.getFecha());
        assertEquals(hora, request.getHora());
        assertEquals("Av. Principal 123", request.getDireccion());
        assertEquals("Competencia gamer", request.getDescripcion());
        assertEquals("GamerFest", request.getOrganizador());
        assertEquals("Internet", request.getServicios());
        assertEquals("Estudio Gamer", request.getExpositores());
        assertEquals(true, request.isDestacado());
        assertEquals("Minecraft", request.getVideojuego());
        assertEquals("Chile", request.getPais());
        assertEquals("Santiago", request.getCiudad());
    }

}