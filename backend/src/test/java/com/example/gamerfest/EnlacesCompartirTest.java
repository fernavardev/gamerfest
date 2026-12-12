package com.example.gamerfest;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class EnlacesCompartirTest {

    @Test
    void deberiaAlmacenarUrlWeb() {
        EnlacesCompartir enlaces = new EnlacesCompartir();

        enlaces.setWebUrl("https://example.com/eventos/1");

        assertEquals("https://example.com/eventos/1", enlaces.getWebUrl());
    }


    @Test
    void deberiaInicializarTodosLosEnlaces() {
        EnlacesCompartir enlaces = new EnlacesCompartir(
                "https://example.com/evento",
                "https://example.com/twitter",
                "https://example.com/facebook",
                "https://example.com/whatsapp");

        assertEquals("https://example.com/evento", enlaces.getWebUrl());
        assertEquals("https://example.com/twitter", enlaces.getTwitter());
        assertEquals("https://example.com/facebook", enlaces.getFacebook());
        assertEquals("https://example.com/whatsapp", enlaces.getWhatsapp());
    }

    @Test
    void deberiaActualizarEnlacesDeRedesSociales() {
        EnlacesCompartir enlaces = new EnlacesCompartir();

        enlaces.setTwitter("https://example.com/twitter");
        enlaces.setFacebook("https://example.com/facebook");
        enlaces.setWhatsapp("https://example.com/whatsapp");

        assertEquals("https://example.com/twitter", enlaces.getTwitter());
        assertEquals("https://example.com/facebook", enlaces.getFacebook());
        assertEquals("https://example.com/whatsapp", enlaces.getWhatsapp());
    }

}