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



    @Test
    void deberiaBuscarEventosMedianteFiltros() {
        var repository = mock(EventoRepository.class);
        var service = crearServicioModeracion(
                repository, mock(ComentarioEventoRepository.class));
        var eventos = List.of(new Evento());

        when(repository.findAll(
                org.mockito.ArgumentMatchers.<org.springframework.data.jpa.domain.Specification<Evento>>any()))
                .thenReturn(eventos);

        var resultado = service.buscar(
                "Festival", "Minecraft", "Torneo", "Chile", "Santiago",
                java.time.LocalDate.of(2026, 12, 20), Modalidad.PRESENCIAL);

        assertEquals(eventos, resultado);
        verify(repository).findAll(
                org.mockito.ArgumentMatchers.<org.springframework.data.jpa.domain.Specification<Evento>>any());
    }

    @Test
    void deberiaCrearEventoConTodosLosDatos() {
        var repository = mock(EventoRepository.class);
        var service = crearServicioModeracion(
                repository, mock(ComentarioEventoRepository.class));
        var datos = new EventoRequest();
        var fecha = java.time.LocalDate.of(2026, 12, 20);
        var hora = java.time.LocalTime.of(15, 30);

        datos.setNombre("Festival Gamer");
        datos.setCategoria("Torneo");
        datos.setFecha(fecha);
        datos.setHora(hora);
        datos.setDireccion("Av. Principal 123");
        datos.setDescripcion("Competencia gamer");
        datos.setOrganizador("GamerFest");
        datos.setServicios("Internet");
        datos.setExpositores("Estudio Gamer");
        datos.setDestacado(true);
        datos.setVideojuego("Minecraft");
        datos.setPais("Chile");
        datos.setCiudad("Santiago");
        datos.setModalidad(Modalidad.PRESENCIAL);

        when(repository.save(any(Evento.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var evento = service.crear(datos, "usuario@test.cl");

        assertEquals("Festival Gamer", evento.getNombre());
        assertEquals("Torneo", evento.getCategoria());
        assertEquals(fecha, evento.getFecha());
        assertEquals(hora, evento.getHora());
        assertEquals("Av. Principal 123", evento.getDireccion());
        assertEquals("Competencia gamer", evento.getDescripcion());
        assertEquals("GamerFest", evento.getOrganizador());
        assertEquals("Internet", evento.getServicios());
        assertEquals("Estudio Gamer", evento.getExpositores());
        assertTrue(evento.isDestacado());
        assertEquals("Minecraft", evento.getVideojuego());
        assertEquals("Chile", evento.getPais());
        assertEquals("Santiago", evento.getCiudad());
        assertEquals(Modalidad.PRESENCIAL, evento.getModalidad());
        assertEquals("usuario@test.cl", evento.getPublicadorEmail());

        verify(repository).save(evento);
    }

    @Test
    void deberiaListarMediaDeEventoExistente() {
        var eventos = mock(EventoRepository.class);
        var media = mock(EventoMediaRepository.class);
        var service = new EventoService(
                eventos, media,
                mock(ComentarioEventoRepository.class),
                mock(AlmacenamientoService.class),
                "http://localhost:8080");

        var archivos = List.of(new EventoMedia());

        when(eventos.findById(1L))
                .thenReturn(java.util.Optional.of(new Evento()));
        when(media.findByEventoId(1L)).thenReturn(archivos);

        assertEquals(archivos, service.listarMedia(1L));
        verify(media).findByEventoId(1L);
    }



    @Test
    void deberiaAgregarMediaAlEventoDelPropietario() {
        var eventos = mock(EventoRepository.class);
        var archivos = mock(EventoMediaRepository.class);
        var almacenamiento = mock(AlmacenamientoService.class);
        var service = new EventoService(
                eventos, archivos,
                mock(ComentarioEventoRepository.class),
                almacenamiento, "http://localhost:8080");

        var evento = new Evento();
        evento.setId(1L);
        evento.setPublicadorEmail("dueno@test.cl");

        var archivo = new org.springframework.mock.web.MockMultipartFile(
                "archivo", "foto.png", "image/png", new byte[]{1, 2, 3});

        when(eventos.findById(1L))
                .thenReturn(java.util.Optional.of(evento));
        when(almacenamiento.guardarMedia(archivo))
                .thenReturn(new AlmacenamientoService.ArchivoGuardado(
                        "/uploads/foto.png", "image/png"));
        when(archivos.save(any(EventoMedia.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var resultado = service.agregarMedia(1L, "dueno@test.cl", archivo);

        assertSame(evento, resultado.getEvento());
        assertEquals("/uploads/foto.png", resultado.getRuta());
        assertEquals("foto.png", resultado.getNombreOriginal());
        assertEquals("image/png", resultado.getContentType());

        verify(almacenamiento).guardarMedia(archivo);
        verify(archivos).save(resultado);
    }

    @Test
    void deberiaGenerarEnlacesCompartidosConDatosCodificados() {
        var eventos = mock(EventoRepository.class);
        var service = crearServicioModeracion(
                eventos, mock(ComentarioEventoRepository.class));

        var evento = new Evento();
        evento.setId(1L);
        evento.setNombre("Festival Gamer");
        evento.setPublicadorEmail("dueno@test.cl");

        when(eventos.findById(1L))
                .thenReturn(java.util.Optional.of(evento));

        var enlaces = service.generarEnlacesCompartir(1L, "dueno@test.cl");

        String url = "http://localhost:8080/eventos/1";
        String urlCodificada = java.net.URLEncoder.encode(
                url, java.nio.charset.StandardCharsets.UTF_8);
        String textoCodificado = java.net.URLEncoder.encode(
                "Mira este evento en GamerFest: Festival Gamer",
                java.nio.charset.StandardCharsets.UTF_8);

        assertEquals(url, enlaces.getWebUrl());
        assertEquals("https://twitter.com/intent/tweet?text="
                + textoCodificado + "&url=" + urlCodificada,
                enlaces.getTwitter());
        assertEquals("https://www.facebook.com/sharer/sharer.php?u="
                + urlCodificada, enlaces.getFacebook());
        assertEquals("https://wa.me/?text="
                + textoCodificado + "%20" + urlCodificada,
                enlaces.getWhatsapp());
    }

}