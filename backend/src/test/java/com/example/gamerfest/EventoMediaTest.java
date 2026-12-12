package com.example.gamerfest;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class EventoMediaTest {

    @Test
    void deberiaAlmacenarRutaYTipoDeContenido() {
        EventoMedia media = new EventoMedia();

        media.setRuta("/uploads/evento.png");
        media.setContentType("image/png");

        assertEquals("/uploads/evento.png", media.getRuta());
        assertEquals("image/png", media.getContentType());
    }


    @Test
    void deberiaInicializarArchivoMedianteConstructor() {
        Evento evento = new Evento();

        EventoMedia media = new EventoMedia(
                evento, "/uploads/evento.png",
                "evento.png", "image/png");

        assertEquals(evento, media.getEvento());
        assertEquals("/uploads/evento.png", media.getRuta());
        assertEquals("evento.png", media.getNombreOriginal());
        assertEquals("image/png", media.getContentType());
    }

    @Test
    void deberiaActualizarIdentificadorYDatosDelArchivo() {
        EventoMedia media = new EventoMedia();
        Evento evento = new Evento();

        media.setId(1L);
        media.setEvento(evento);
        media.setNombreOriginal("imagen.png");

        assertEquals(Long.valueOf(1L), media.getId());
        assertEquals(evento, media.getEvento());
        assertEquals("imagen.png", media.getNombreOriginal());
    }

}