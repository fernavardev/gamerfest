package com.example.gamerfest;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EventoMediaTest {

    @Test
    void deberiaAlmacenarMetadatosYDistinguirTipos() {
        EventoMedia media = new EventoMedia();

        media.setId(3L);
        media.setRuta("/uploads/a.png");
        media.setNombreOriginal("a.png");
        media.setContentType("image/png");

        assertEquals(3L, media.getId());
        assertEquals("/uploads/a.png", media.getRuta());
        assertEquals("a.png", media.getNombreOriginal());
        assertEquals("image/png", media.getContentType());
        assertTrue(media.isImagen());
        assertFalse(media.isVideo());

        media.setContentType("video/mp4");
        assertTrue(media.isVideo());
        assertFalse(media.isImagen());

        media.setContentType("application/pdf");
        assertFalse(media.isImagen());
        assertFalse(media.isVideo());

        media.setContentType(null);
        assertFalse(media.isImagen());
        assertFalse(media.isVideo());
    }
}
