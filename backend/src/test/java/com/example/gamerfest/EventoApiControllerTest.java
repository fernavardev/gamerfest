package com.example.gamerfest;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class EventoApiControllerTest {

    @Test
    void deberiaRetornarEventoPorId() throws Exception {
        EventoService service = mock(EventoService.class);
        EventoApiController controller = new EventoApiController(service);

        MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).build();

        Evento evento = new Evento();
        evento.setNombre("GamerFest Test");

        when(service.buscarPorId(1L)).thenReturn(Optional.of(evento));

        mvc.perform(get("/api/eventos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("GamerFest Test"));

        verify(service).buscarPorId(1L);
    }


    @Test
    void deberiaListarEventosConFiltros() {
        var service = mock(EventoService.class);
        var controller = new EventoApiController(service);
        var fecha = java.time.LocalDate.of(2026, 12, 20);
        var eventos = java.util.List.of(new Evento());

        when(service.buscar("Festival", "Minecraft", "Torneo",
                "Chile", "Santiago", fecha, Modalidad.PRESENCIAL))
                .thenReturn(eventos);

        org.junit.jupiter.api.Assertions.assertEquals(eventos,
                controller.listarEventos("Festival", "Minecraft", "Torneo",
                        "Chile", "Santiago", fecha, Modalidad.PRESENCIAL));
    }

    @Test
    void deberiaListarEventosDelUsuarioAutenticado() {
        var service = mock(EventoService.class);
        var controller = new EventoApiController(service);
        var auth = mock(org.springframework.security.core.Authentication.class);
        var eventos = java.util.List.of(new Evento());

        when(auth.getName()).thenReturn("usuario@test.cl");
        when(service.listarPorPublicador("usuario@test.cl")).thenReturn(eventos);

        org.junit.jupiter.api.Assertions.assertEquals(
                eventos, controller.misEventos(auth));

        verify(service).listarPorPublicador("usuario@test.cl");
    }

    @Test
    void deberiaResponder404CuandoEventoNoExiste() {
        var service = mock(EventoService.class);
        var controller = new EventoApiController(service);

        when(service.buscarPorId(99L)).thenReturn(java.util.Optional.empty());

        org.junit.jupiter.api.Assertions.assertEquals(
                404, controller.detalleEvento(99L).getStatusCode().value());
    }

    @Test
    void deberiaCrearEventoYResponder201() {
        var service = mock(EventoService.class);
        var controller = new EventoApiController(service);
        var auth = mock(org.springframework.security.core.Authentication.class);
        var request = new EventoRequest();
        var evento = new Evento();

        when(auth.getName()).thenReturn("usuario@test.cl");
        when(service.crear(request, "usuario@test.cl")).thenReturn(evento);

        var respuesta = controller.crearEvento(auth, request);

        org.junit.jupiter.api.Assertions.assertEquals(
                201, respuesta.getStatusCode().value());
        org.junit.jupiter.api.Assertions.assertSame(evento, respuesta.getBody());

        verify(service).crear(request, "usuario@test.cl");
    }

    @Test
    void deberiaListarArchivosMultimedia() {
        var service = mock(EventoService.class);
        var controller = new EventoApiController(service);
        var archivos = java.util.List.of(new EventoMedia());

        when(service.listarMedia(1L)).thenReturn(archivos);

        org.junit.jupiter.api.Assertions.assertEquals(
                archivos, controller.listarMedia(1L));
    }

    @Test
    void deberiaAgregarArchivoMultimediaYResponder201() {
        var service = mock(EventoService.class);
        var controller = new EventoApiController(service);
        var auth = mock(org.springframework.security.core.Authentication.class);
        var archivo = mock(org.springframework.web.multipart.MultipartFile.class);
        var media = new EventoMedia();

        when(auth.getName()).thenReturn("usuario@test.cl");
        when(service.agregarMedia(1L, "usuario@test.cl", archivo))
                .thenReturn(media);

        var respuesta = controller.agregarMedia(auth, 1L, archivo);

        org.junit.jupiter.api.Assertions.assertEquals(
                201, respuesta.getStatusCode().value());
        org.junit.jupiter.api.Assertions.assertSame(media, respuesta.getBody());

        verify(service).agregarMedia(1L, "usuario@test.cl", archivo);
    }

    @Test
    void deberiaEliminarArchivoMultimediaYResponder204() {
        var service = mock(EventoService.class);
        var controller = new EventoApiController(service);
        var auth = mock(org.springframework.security.core.Authentication.class);

        when(auth.getName()).thenReturn("usuario@test.cl");

        var respuesta = controller.eliminarMedia(auth, 1L, 2L);

        org.junit.jupiter.api.Assertions.assertEquals(
                204, respuesta.getStatusCode().value());
        verify(service).eliminarMedia(1L, 2L, "usuario@test.cl");
    }

    @Test
    void deberiaListarComentariosDelEvento() {
        var service = mock(EventoService.class);
        var controller = new EventoApiController(service);
        var comentarios = java.util.List.of(new ComentarioEvento());

        when(service.listarComentarios(1L)).thenReturn(comentarios);

        org.junit.jupiter.api.Assertions.assertEquals(
                comentarios, controller.listarComentarios(1L));
    }

    @Test
    void deberiaAgregarComentarioYResponder201() {
        var service = mock(EventoService.class);
        var controller = new EventoApiController(service);
        var auth = mock(org.springframework.security.core.Authentication.class);
        var request = mock(ComentarioRequest.class);
        var comentario = new ComentarioEvento();

        when(auth.getName()).thenReturn("usuario@test.cl");
        when(request.getTexto()).thenReturn("Excelente evento");
        when(request.getValoracion()).thenReturn(5);
        when(service.agregarComentario(
                1L, "usuario@test.cl", "Excelente evento", 5))
                .thenReturn(comentario);

        var respuesta = controller.agregarComentario(auth, 1L, request);

        org.junit.jupiter.api.Assertions.assertEquals(
                201, respuesta.getStatusCode().value());
        org.junit.jupiter.api.Assertions.assertSame(
                comentario, respuesta.getBody());

        verify(service).agregarComentario(
                1L, "usuario@test.cl", "Excelente evento", 5);
    }

    @Test
    void deberiaObtenerEnlacesParaCompartirEvento() {
        var service = mock(EventoService.class);
        var controller = new EventoApiController(service);
        var auth = mock(org.springframework.security.core.Authentication.class);
        var enlaces = new EnlacesCompartir();

        when(auth.getName()).thenReturn("usuario@test.cl");
        when(service.generarEnlacesCompartir(1L, "usuario@test.cl"))
                .thenReturn(enlaces);

        org.junit.jupiter.api.Assertions.assertSame(
                enlaces, controller.compartirEvento(auth, 1L));

        verify(service).generarEnlacesCompartir(1L, "usuario@test.cl");
    }

}