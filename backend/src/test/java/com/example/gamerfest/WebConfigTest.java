package com.example.gamerfest;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.nio.file.Path;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistration;

class WebConfigTest {

    @Test
    void deberiaConfigurarRutaDeRecursosMultimedia() throws Exception {
        ResourceHandlerRegistry registry =
                mock(ResourceHandlerRegistry.class);

        ResourceHandlerRegistration registration =
                mock(ResourceHandlerRegistration.class);

        when(registry.addResourceHandler("/uploads/**"))
                .thenReturn(registration);

        WebConfig config = new WebConfig("uploads");

        String ubicacion = Path.of("uploads")
                .toAbsolutePath()
                .normalize()
                .toUri()
                .toString();

        String esperada = ubicacion.endsWith("/")
                ? ubicacion : ubicacion + "/";

        config.addResourceHandlers(registry);

        verify(registry).addResourceHandler("/uploads/**");
        verify(registration).addResourceLocations(esperada);
    }


    @Test
    void deberiaConfigurarRutaDeDirectorioExistente(
            @org.junit.jupiter.api.io.TempDir Path directorio) {

        var registry = mock(ResourceHandlerRegistry.class);
        var registration = mock(ResourceHandlerRegistration.class);

        when(registry.addResourceHandler("/uploads/**"))
                .thenReturn(registration);

        var config = new WebConfig(directorio.toString());

        String ubicacion = directorio.toAbsolutePath()
                .normalize().toUri().toString();

        assertTrue(ubicacion.endsWith("/"));

        config.addResourceHandlers(registry);

        verify(registration).addResourceLocations(ubicacion);
    }

    @Test
    void deberiaAgregarBarraARutaDeDirectorioInexistente(
            @org.junit.jupiter.api.io.TempDir Path directorio) {

        var registry = mock(ResourceHandlerRegistry.class);
        var registration = mock(ResourceHandlerRegistration.class);

        when(registry.addResourceHandler("/uploads/**"))
                .thenReturn(registration);

        Path destino = directorio.resolve("inexistente");
        var config = new WebConfig(destino.toString());

        String ubicacion = destino.toAbsolutePath()
                .normalize().toUri().toString();

        assertFalse(ubicacion.endsWith("/"));

        config.addResourceHandlers(registry);

        verify(registration).addResourceLocations(ubicacion + "/");
    }

}