package com.example.gamerfest;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.List;

class EventoServiceTest {


    @Test
    void deberiaListarTodosLosEventos() throws Exception {
        EventoRepository repository = mock(EventoRepository.class);

        EventoService service = new EventoService(
                repository,
                mock(EventoMediaRepository.class),
                mock(ComentarioEventoRepository.class),
                mock(AlmacenamientoService.class),
                "http://localhost:8080");

        Evento evento = new Evento();
        evento.setNombre("GamerFest Test");

        when(repository.findAll()).thenReturn(List.of(evento));

        List<Evento> resultado = service.listarTodos();

        assertEquals(1, resultado.size());
        assertEquals("GamerFest Test", resultado.get(0).getNombre());
        verify(repository).findAll();
    }

    private EventoService crearServicioModeracion(
            EventoRepository eventos,
            ComentarioEventoRepository comentarios) {

        return new EventoService(
                eventos,
                mock(EventoMediaRepository.class),
                comentarios,
                mock(AlmacenamientoService.class),
                "http://localhost:8080");
    }

    @Test
    void deberiaEliminarComentarioOfensivo() {
        EventoRepository eventos = mock(EventoRepository.class);
        ComentarioEventoRepository comentarios =
                mock(ComentarioEventoRepository.class);

        Evento evento = new Evento();
        evento.setId(1L);

        ComentarioEvento comentario =
                new ComentarioEvento(evento, "usuario@test.cl", "Comentario", 3);

        when(eventos.findById(1L)).thenReturn(java.util.Optional.of(evento));
        when(comentarios.findById(2L)).thenReturn(java.util.Optional.of(comentario));

        EventoService service = crearServicioModeracion(eventos, comentarios);

        service.eliminarComentarioOfensivo(1L, 2L);

        verify(comentarios).delete(comentario);
    }

    @Test
    void deberiaRechazarModeracionDeEventoInexistente() {
        EventoRepository eventos = mock(EventoRepository.class);
        ComentarioEventoRepository comentarios =
                mock(ComentarioEventoRepository.class);

        when(eventos.findById(1L)).thenReturn(java.util.Optional.empty());

        EventoService service = crearServicioModeracion(eventos, comentarios);

        var error = assertThrows(
                org.springframework.web.server.ResponseStatusException.class,
                () -> service.eliminarComentarioOfensivo(1L, 2L));

        assertEquals(org.springframework.http.HttpStatus.NOT_FOUND,
                error.getStatusCode());

        verifyNoInteractions(comentarios);
    }

    @Test
    void deberiaRechazarComentarioInexistente() {
        EventoRepository eventos = mock(EventoRepository.class);
        ComentarioEventoRepository comentarios =
                mock(ComentarioEventoRepository.class);

        when(eventos.findById(1L))
                .thenReturn(java.util.Optional.of(new Evento()));
        when(comentarios.findById(2L))
                .thenReturn(java.util.Optional.empty());

        EventoService service = crearServicioModeracion(eventos, comentarios);

        var error = assertThrows(
                org.springframework.web.server.ResponseStatusException.class,
                () -> service.eliminarComentarioOfensivo(1L, 2L));

        assertEquals(org.springframework.http.HttpStatus.NOT_FOUND,
                error.getStatusCode());

        verify(comentarios, never()).delete(any());
    }

    @Test
    void deberiaRechazarComentarioDeOtroEvento() {
        EventoRepository eventos = mock(EventoRepository.class);
        ComentarioEventoRepository comentarios =
                mock(ComentarioEventoRepository.class);

        Evento evento = new Evento();
        evento.setId(1L);

        Evento otroEvento = new Evento();
        otroEvento.setId(3L);

        ComentarioEvento comentario =
                new ComentarioEvento(otroEvento, "usuario@test.cl", "Comentario", 3);

        when(eventos.findById(1L)).thenReturn(java.util.Optional.of(evento));
        when(comentarios.findById(2L)).thenReturn(java.util.Optional.of(comentario));

        EventoService service = crearServicioModeracion(eventos, comentarios);

        var error = assertThrows(
                org.springframework.web.server.ResponseStatusException.class,
                () -> service.eliminarComentarioOfensivo(1L, 2L));

        assertEquals(org.springframework.http.HttpStatus.NOT_FOUND,
                error.getStatusCode());

        verify(comentarios, never()).delete(any());
    }

    @Test
    void deberiaRechazarComentarioSinEventoAsociado() {
        EventoRepository eventos = mock(EventoRepository.class);
        ComentarioEventoRepository comentarios =
                mock(ComentarioEventoRepository.class);

        when(eventos.findById(1L))
                .thenReturn(java.util.Optional.of(new Evento()));
        when(comentarios.findById(2L))
                .thenReturn(java.util.Optional.of(new ComentarioEvento()));

        EventoService service = crearServicioModeracion(eventos, comentarios);

        var error = assertThrows(
                org.springframework.web.server.ResponseStatusException.class,
                () -> service.eliminarComentarioOfensivo(1L, 2L));

        assertEquals(org.springframework.http.HttpStatus.NOT_FOUND,
                error.getStatusCode());

        verify(comentarios, never()).delete(any());
    }


    @Test
    void deberiaAgregarComentarioValido() {
        EventoRepository eventos = mock(EventoRepository.class);
        ComentarioEventoRepository comentarios =
                mock(ComentarioEventoRepository.class);

        Evento evento = new Evento();
        evento.setId(1L);

        when(eventos.findById(1L))
                .thenReturn(java.util.Optional.of(evento));

        when(comentarios.save(any(ComentarioEvento.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        EventoService service = crearServicioModeracion(eventos, comentarios);

        ComentarioEvento resultado = service.agregarComentario(
                1L, "usuario@test.cl", "  Buen evento  ", 5);

        assertEquals("Buen evento", resultado.getTexto());
        assertEquals(5, resultado.getValoracion());
        assertEquals("usuario@test.cl", resultado.getAutorEmail());
        assertEquals(evento, resultado.getEvento());

        verify(comentarios).save(resultado);
    }

    @Test
    void deberiaRechazarComentariosInvalidos() {
        EventoRepository eventos = mock(EventoRepository.class);
        ComentarioEventoRepository comentarios =
                mock(ComentarioEventoRepository.class);

        EventoService service = crearServicioModeracion(eventos, comentarios);

        String[] textos = {null, "", "   "};

        for (String texto : textos) {
            var error = assertThrows(
                    org.springframework.web.server.ResponseStatusException.class,
                    () -> service.agregarComentario(
                            1L, "usuario@test.cl", texto, 3));

            assertEquals(org.springframework.http.HttpStatus.BAD_REQUEST,
                    error.getStatusCode());
        }

        for (int valoracion : new int[]{0, 6}) {
            var error = assertThrows(
                    org.springframework.web.server.ResponseStatusException.class,
                    () -> service.agregarComentario(
                            1L, "usuario@test.cl", "Comentario", valoracion));

            assertEquals(org.springframework.http.HttpStatus.BAD_REQUEST,
                    error.getStatusCode());
        }

        verifyNoInteractions(eventos, comentarios);
    }

    @Test
    void deberiaCalcularPromedioDeValoraciones() {
        EventoRepository eventos = mock(EventoRepository.class);
        ComentarioEventoRepository comentarios =
                mock(ComentarioEventoRepository.class);

        Evento evento = new Evento();

        when(eventos.findById(1L))
                .thenReturn(java.util.Optional.of(evento));

        when(comentarios.findByEventoIdOrderByCreadoEnDesc(1L))
                .thenReturn(List.of(
                        new ComentarioEvento(evento, "a@test.cl", "A", 5),
                        new ComentarioEvento(evento, "b@test.cl", "B", 4),
                        new ComentarioEvento(evento, "c@test.cl", "C", 4)));

        EventoService service = crearServicioModeracion(eventos, comentarios);

        assertEquals(4.3, service.promedioValoracion(1L), 0.001);
    }

    @Test
    void deberiaRetornarPromedioNuloSinComentarios() {
        EventoRepository eventos = mock(EventoRepository.class);
        ComentarioEventoRepository comentarios =
                mock(ComentarioEventoRepository.class);

        when(eventos.findById(1L))
                .thenReturn(java.util.Optional.of(new Evento()));

        when(comentarios.findByEventoIdOrderByCreadoEnDesc(1L))
                .thenReturn(List.of());

        EventoService service = crearServicioModeracion(eventos, comentarios);

        assertNull(service.promedioValoracion(1L));
    }

    @Test
    void deberiaValidarPermisosDelPropietario() {
        EventoService service = crearServicioModeracion(
                mock(EventoRepository.class),
                mock(ComentarioEventoRepository.class));

        Evento evento = new Evento();
        evento.setPublicadorEmail("dueno@test.cl");

        assertDoesNotThrow(
                () -> service.exigirEsDueno(evento, "DUENO@test.cl"));

        var error = assertThrows(
                org.springframework.web.server.ResponseStatusException.class,
                () -> service.exigirEsDueno(evento, "otro@test.cl"));

        assertEquals(org.springframework.http.HttpStatus.FORBIDDEN,
                error.getStatusCode());

        evento.setPublicadorEmail(null);

        var sinPropietario = assertThrows(
                org.springframework.web.server.ResponseStatusException.class,
                () -> service.exigirEsDueno(evento, "dueno@test.cl"));

        assertEquals(org.springframework.http.HttpStatus.FORBIDDEN,
                sinPropietario.getStatusCode());
    }

    @Test
    void deberiaConsultarEventosPorIdYPublicador() {
        EventoRepository eventos = mock(EventoRepository.class);

        Evento evento = new Evento();
        evento.setId(1L);

        when(eventos.findById(1L))
                .thenReturn(java.util.Optional.of(evento));

        when(eventos.findByPublicadorEmail("dueno@test.cl"))
                .thenReturn(List.of(evento));

        EventoService service = crearServicioModeracion(
                eventos, mock(ComentarioEventoRepository.class));

        assertEquals(evento, service.buscarPorId(1L).orElseThrow());
        assertEquals(List.of(evento),
                service.listarPorPublicador("dueno@test.cl"));
    }

    @Test
    void deberiaInicializarEventosSoloCuandoNoExisten() {
        EventoRepository eventos = mock(EventoRepository.class);

        EventoService service = crearServicioModeracion(
                eventos, mock(ComentarioEventoRepository.class));

        when(eventos.count()).thenReturn(0L);

        service.inicializarEventos();

        verify(eventos).saveAll(argThat(lista -> {
            int cantidad = 0;
            for (Evento evento : lista) {
                cantidad++;
            }
            return cantidad == 3;
        }));

        clearInvocations(eventos);

        when(eventos.count()).thenReturn(3L);

        service.inicializarEventos();

        verify(eventos, never()).saveAll(any());
    }

    @Test
    void deberiaEliminarMediaDelEvento() {
        EventoRepository eventos = mock(EventoRepository.class);
        EventoMediaRepository archivos = mock(EventoMediaRepository.class);

        Evento evento = new Evento();
        evento.setId(1L);
        evento.setPublicadorEmail("dueno@test.cl");

        EventoMedia media = mock(EventoMedia.class);

        when(media.getEvento()).thenReturn(evento);
        when(eventos.findById(1L))
                .thenReturn(java.util.Optional.of(evento));
        when(archivos.findById(2L))
                .thenReturn(java.util.Optional.of(media));

        EventoService service = new EventoService(
                eventos, archivos,
                mock(ComentarioEventoRepository.class),
                mock(AlmacenamientoService.class),
                "http://localhost:8080/");

        service.eliminarMedia(1L, 2L, "dueno@test.cl");

        verify(archivos).delete(media);
    }

    @Test
    void deberiaRechazarEliminacionDeMediaInvalida() {
        EventoRepository eventos = mock(EventoRepository.class);
        EventoMediaRepository archivos = mock(EventoMediaRepository.class);

        Evento evento = new Evento();
        evento.setId(1L);
        evento.setPublicadorEmail("dueno@test.cl");

        when(eventos.findById(1L))
                .thenReturn(java.util.Optional.of(evento));

        EventoService service = new EventoService(
                eventos, archivos,
                mock(ComentarioEventoRepository.class),
                mock(AlmacenamientoService.class),
                "http://localhost:8080");

        when(archivos.findById(2L))
                .thenReturn(java.util.Optional.empty());

        var inexistente = assertThrows(
                org.springframework.web.server.ResponseStatusException.class,
                () -> service.eliminarMedia(1L, 2L, "dueno@test.cl"));

        assertEquals(org.springframework.http.HttpStatus.NOT_FOUND,
                inexistente.getStatusCode());

        Evento otroEvento = new Evento();
        otroEvento.setId(3L);

        EventoMedia media = mock(EventoMedia.class);

        when(media.getEvento()).thenReturn(otroEvento);
        when(archivos.findById(2L))
                .thenReturn(java.util.Optional.of(media));

        var otro = assertThrows(
                org.springframework.web.server.ResponseStatusException.class,
                () -> service.eliminarMedia(1L, 2L, "dueno@test.cl"));

        assertEquals(org.springframework.http.HttpStatus.NOT_FOUND,
                otro.getStatusCode());

        when(media.getEvento()).thenReturn(null);

        var sinEvento = assertThrows(
                org.springframework.web.server.ResponseStatusException.class,
                () -> service.eliminarMedia(1L, 2L, "dueno@test.cl"));

        assertEquals(org.springframework.http.HttpStatus.NOT_FOUND,
                sinEvento.getStatusCode());

        verify(archivos, never()).delete(any());
    }

}