package com.example.gamerfest;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CustomAuthenticationProviderTest {

    @AfterEach
    void limpiarRequestAttributes() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void deberiaAutenticarAsignarRolYGuardarToken() {
        BackendApiClient client = mock(BackendApiClient.class);
        TokenStore tokenStore = new TokenStore();
        CustomAuthenticationProvider provider =
                new CustomAuthenticationProvider(client, tokenStore);

        when(client.login("usuario", "password-test"))
                .thenReturn(new LoginResponse("token-test", "ADMIN"));

        MockHttpServletRequest request = new MockHttpServletRequest();
        RequestContextHolder.setRequestAttributes(
                new ServletRequestAttributes(request));

        Authentication authentication = provider.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(
                        "usuario", "password-test"));

        assertTrue(authentication.isAuthenticated());
        assertEquals("usuario", authentication.getName());
        assertTrue(authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
        assertEquals(
                "token-test",
                tokenStore.requireToken(request.getSession()));
    }

    @Test
    void deberiaRechazarUsernameNulo() {
        CustomAuthenticationProvider provider =
                new CustomAuthenticationProvider(
                        mock(BackendApiClient.class), new TokenStore());

        // getName() de UsernamePasswordAuthenticationToken nunca es null;
        // usamos un mock para ejercer la rama username == null.
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn(null);
        when(auth.getCredentials()).thenReturn("clave");

        assertThrows(
                BadCredentialsException.class,
                () -> provider.authenticate(auth));
    }

    @Test
    void deberiaRechazarUsernameEnBlanco() {
        CustomAuthenticationProvider provider =
                new CustomAuthenticationProvider(
                        mock(BackendApiClient.class), new TokenStore());

        assertThrows(
                BadCredentialsException.class,
                () -> provider.authenticate(
                        UsernamePasswordAuthenticationToken.unauthenticated(
                                "  ", "clave")));
    }

    @Test
    void deberiaRechazarCredentialsNulas() {
        CustomAuthenticationProvider provider =
                new CustomAuthenticationProvider(
                        mock(BackendApiClient.class), new TokenStore());

        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken("usuario", null);

        assertThrows(
                BadCredentialsException.class,
                () -> provider.authenticate(auth));
    }

    @Test
    void deberiaFallarSiNoHayRequestAttributes() {
        BackendApiClient client = mock(BackendApiClient.class);
        CustomAuthenticationProvider provider =
                new CustomAuthenticationProvider(client, new TokenStore());

        when(client.login("usuario", "clave"))
                .thenReturn(new LoginResponse("token", "USER"));

        AuthenticationServiceException ex = assertThrows(
                AuthenticationServiceException.class,
                () -> provider.authenticate(
                        UsernamePasswordAuthenticationToken.unauthenticated(
                                "usuario", "clave")));

        assertTrue(ex.getMessage().contains("solicitud"));
    }

    @Test
    void deberiaMapearErrorDelBackendABadCredentials() {
        BackendApiClient client = mock(BackendApiClient.class);
        CustomAuthenticationProvider provider =
                new CustomAuthenticationProvider(client, new TokenStore());

        RestClientResponseException causa = new RestClientResponseException(
                "unauthorized",
                HttpStatus.UNAUTHORIZED.value(),
                "Unauthorized",
                null,
                null,
                null);

        when(client.login("usuario", "mala")).thenThrow(causa);

        MockHttpServletRequest request = new MockHttpServletRequest();
        RequestContextHolder.setRequestAttributes(
                new ServletRequestAttributes(request));

        BadCredentialsException ex = assertThrows(
                BadCredentialsException.class,
                () -> provider.authenticate(
                        UsernamePasswordAuthenticationToken.unauthenticated(
                                "usuario", "mala")));

        assertSame(causa, ex.getCause());
    }

    @Test
    void deberiaSoportarUsernamePasswordAuthenticationToken() {
        CustomAuthenticationProvider provider =
                new CustomAuthenticationProvider(
                        mock(BackendApiClient.class), new TokenStore());

        assertTrue(provider.supports(
                UsernamePasswordAuthenticationToken.class));
        assertFalse(provider.supports(Authentication.class));
        assertFalse(provider.supports(String.class));
    }
}
