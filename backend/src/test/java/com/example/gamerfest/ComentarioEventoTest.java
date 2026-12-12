package com.example.gamerfest;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ComentarioEventoTest {

    @Test
    void deberiaAlmacenarTextoYValoracion() {
        ComentarioEvento comentario = new ComentarioEvento();

        comentario.setTexto("Excelente evento");
        comentario.setValoracion(5);

        assertEquals("Excelente evento", comentario.getTexto());
        assertEquals(5, comentario.getValoracion());
    }


    @Test
    void deberiaAlmacenarIdentificadorAutorEventoYFecha() {
        ComentarioEvento comentario = new ComentarioEvento();
        Evento evento = new Evento();
        var fecha = java.time.Instant.parse("2026-12-11T12:00:00Z");

        comentario.setId(1L);
        comentario.setEvento(evento);
        comentario.setAutorEmail("usuario@example.com");
        comentario.setCreadoEn(fecha);

        assertEquals(Long.valueOf(1L), comentario.getId());
        assertEquals(evento, comentario.getEvento());
        assertEquals("usuario@example.com", comentario.getAutorEmail());
        assertEquals(fecha, comentario.getCreadoEn());
    }



    @Test
    void deberiaConservarFechaDeCreacionExistente() {
        var comentario = new ComentarioEvento();
        var fecha = java.time.Instant.parse("2026-12-01T12:00:00Z");

        comentario.setCreadoEn(fecha);
        comentario.onCreate();

        assertEquals(fecha, comentario.getCreadoEn());
    }

}