package com.example.gamerfest;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;

import static org.junit.jupiter.api.Assertions.*;

class TokenStoreTest {

    @Test
    void deberiaRequerirAlmacenarYRecuperarToken() {
        TokenStore tokenStore = new TokenStore();
        MockHttpSession session = new MockHttpSession();

        assertThrows(
                AuthenticationCredentialsNotFoundException.class,
                () -> tokenStore.requireToken(session));

        tokenStore.save(session, "token-test");

        assertEquals("token-test", tokenStore.requireToken(session));
    }

    @Test
    void deberiaRechazarTokenEnBlanco() {
        TokenStore tokenStore = new TokenStore();
        MockHttpSession session = new MockHttpSession();
        tokenStore.save(session, "   ");

        assertThrows(
                AuthenticationCredentialsNotFoundException.class,
                () -> tokenStore.requireToken(session));
    }

    @Test
    void deberiaRechazarAtributoQueNoEsString() {
        TokenStore tokenStore = new TokenStore();
        MockHttpSession session = new MockHttpSession();
        session.setAttribute(
                TokenStore.class.getName() + ".token",
                12345);

        assertThrows(
                AuthenticationCredentialsNotFoundException.class,
                () -> tokenStore.requireToken(session));
    }
}
