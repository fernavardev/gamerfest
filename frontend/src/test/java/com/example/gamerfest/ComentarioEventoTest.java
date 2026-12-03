package com.example.gamerfest;

import java.time.Instant;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ComentarioEventoTest {

    @Test
    void deberiaAlmacenarTodosLosCampos() {
        ComentarioEvento comentario = new ComentarioEvento();
        Instant creadoEn = Instant.parse("2026-01-01T12:00:00Z");

        comentario.setId(4L);
        comentario.setAutorEmail("autor@test.com");
        comentario.setTexto("Excelente evento");
        comentario.setValoracion(5);
        comentario.setCreadoEn(creadoEn);

        assertEquals(4L, comentario.getId());
        assertEquals("autor@test.com", comentario.getAutorEmail());
        assertEquals("Excelente evento", comentario.getTexto());
        assertEquals(5, comentario.getValoracion());
        assertEquals(creadoEn, comentario.getCreadoEn());
    }
}
