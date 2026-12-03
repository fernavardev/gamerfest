package com.example.gamerfest;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EnlacesCompartirTest {

    @Test
    void deberiaAlmacenarTodosLosEnlaces() {
        EnlacesCompartir enlaces = new EnlacesCompartir();

        enlaces.setWebUrl("https://example.com/eventos/1");
        enlaces.setTwitter("https://twitter.com/share");
        enlaces.setFacebook("https://facebook.com/share");
        enlaces.setWhatsapp("https://wa.me/share");

        assertEquals("https://example.com/eventos/1", enlaces.getWebUrl());
        assertEquals("https://twitter.com/share", enlaces.getTwitter());
        assertEquals("https://facebook.com/share", enlaces.getFacebook());
        assertEquals("https://wa.me/share", enlaces.getWhatsapp());
    }
}
