package com.example.gamerfest;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpSession;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class MisEventosControllerTest {

    private BackendApiClient client;
    private MockMvc mvc;
    private MockMvc mvcConSlash;

    private InternalResourceViewResolver viewResolver() {
        InternalResourceViewResolver resolver =
                new InternalResourceViewResolver();
        resolver.setPrefix("/templates/");
        resolver.setSuffix(".html");
        return resolver;
    }

    @BeforeEach
    void setUp() {
        client = mock(BackendApiClient.class);
        mvc = MockMvcBuilders.standaloneSetup(
                        new MisEventosController(client, "http://localhost:8081"))
                .setViewResolvers(viewResolver())
                .build();
        mvcConSlash = MockMvcBuilders.standaloneSetup(
                        new MisEventosController(client, "http://localhost:8081/"))
                .setViewResolvers(viewResolver())
                .build();
    }

    @Test
    void deberiaMostrarEventosDelUsuario() throws Exception {
        Evento evento = new Evento();
        evento.setId(1L);
        evento.setNombre("Mi evento");

        List<Evento> eventos = List.of(evento);
        EnlacesCompartir enlaces = new EnlacesCompartir();

        when(client.listarMisEventos(any(HttpSession.class)))
                .thenReturn(eventos);
        when(client.listarMedia(any(HttpSession.class), eq(1L)))
                .thenReturn(List.of());
        when(client.obtenerEnlacesCompartir(any(HttpSession.class), eq(1L)))
                .thenReturn(enlaces);

        mvc.perform(get("/mis-eventos"))
                .andExpect(status().isOk())
                .andExpect(view().name("mis-eventos"))
                .andExpect(model().attribute("eventos", eventos))
                .andExpect(model().attribute(
                        "mediaPorEvento", Map.of(1L, List.of())))
                .andExpect(model().attribute(
                        "compartirPorEvento", Map.of(1L, enlaces)));
    }

    @Test
    void deberiaMostrarMediaConUrlsPublicas() throws Exception {
        Evento evento = new Evento();
        evento.setId(2L);

        EventoMedia relativa = new EventoMedia();
        relativa.setRuta("uploads/a.png");
        EventoMedia absolutaHttp = new EventoMedia();
        absolutaHttp.setRuta("http://cdn.test/b.png");
        EventoMedia absolutaHttps = new EventoMedia();
        absolutaHttps.setRuta("https://cdn.test/c.png");
        EventoMedia blank = new EventoMedia();
        blank.setRuta(" ");
        EventoMedia nula = new EventoMedia();
        nula.setRuta(null);
        EventoMedia conSlash = new EventoMedia();
        conSlash.setRuta("/uploads/d.png");

        EnlacesCompartir enlaces = new EnlacesCompartir();

        when(client.listarMisEventos(any(HttpSession.class)))
                .thenReturn(List.of(evento));
        when(client.listarMedia(any(HttpSession.class), eq(2L)))
                .thenReturn(List.of(
                        relativa, absolutaHttp, absolutaHttps, blank, nula, conSlash));
        when(client.obtenerEnlacesCompartir(any(HttpSession.class), eq(2L)))
                .thenReturn(enlaces);

        mvc.perform(get("/mis-eventos"))
                .andExpect(status().isOk())
                .andExpect(result -> {
                    @SuppressWarnings("unchecked")
                    Map<Long, List<EventoMediaVista>> mediaPorEvento =
                            (Map<Long, List<EventoMediaVista>>) result
                                    .getModelAndView()
                                    .getModel()
                                    .get("mediaPorEvento");
                    List<EventoMediaVista> vistas = mediaPorEvento.get(2L);
                    assertEquals(
                            "http://localhost:8081/uploads/a.png",
                            vistas.get(0).url());
                    assertEquals("http://cdn.test/b.png", vistas.get(1).url());
                    assertEquals("https://cdn.test/c.png", vistas.get(2).url());
                    assertNull(vistas.get(3).url());
                    assertNull(vistas.get(4).url());
                    assertEquals(
                            "http://localhost:8081/uploads/d.png",
                            vistas.get(5).url());
                });

        mvcConSlash.perform(get("/mis-eventos"))
                .andExpect(status().isOk())
                .andExpect(result -> {
                    @SuppressWarnings("unchecked")
                    Map<Long, List<EventoMediaVista>> mediaPorEvento =
                            (Map<Long, List<EventoMediaVista>>) result
                                    .getModelAndView()
                                    .getModel()
                                    .get("mediaPorEvento");
                    assertEquals(
                            "http://localhost:8081/uploads/a.png",
                            mediaPorEvento.get(2L).get(0).url());
                });
    }

    @Test
    void deberiaMostrarFormularioDeCrearEvento() throws Exception {
        mvc.perform(get("/mis-eventos/nuevo"))
                .andExpect(status().isOk())
                .andExpect(view().name("crear-evento"));
    }

    @Test
    void deberiaCrearEventoConServiciosYExpositoresNulos() throws Exception {
        mvc.perform(post("/mis-eventos/nuevo")
                        .param("nombre", "Nuevo")
                        .param("categoria", "Torneo")
                        .param("fecha", "2026-07-01")
                        .param("hora", "18:30:00")
                        .param("direccion", "Calle 1")
                        .param("descripcion", "Desc")
                        .param("organizador", "Org")
                        .param("videojuego", "LoL")
                        .param("pais", "Chile")
                        .param("ciudad", "Santiago")
                        .param("modalidad", "Presencial"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/mis-eventos"))
                .andExpect(flash().attribute(
                        "mensaje", "Evento creado correctamente."));

        ArgumentCaptor<Evento> captor = ArgumentCaptor.forClass(Evento.class);
        verify(client).crearEvento(any(HttpSession.class), captor.capture());

        Evento creado = captor.getValue();
        assertEquals("Nuevo", creado.getNombre());
        assertEquals(LocalDate.of(2026, 7, 1), creado.getFecha());
        assertEquals(LocalTime.of(18, 30), creado.getHora());
        assertEquals("", creado.getServicios());
        assertEquals("", creado.getExpositores());
        assertFalse(creado.isDestacado());
    }

    @Test
    void deberiaCrearEventoConCamposOpcionalesYDestacado() throws Exception {
        mvc.perform(post("/mis-eventos/nuevo")
                        .param("nombre", "Destacado")
                        .param("categoria", "Meetup")
                        .param("fecha", "2026-08-01")
                        .param("hora", "10:00:00")
                        .param("direccion", "Calle 2")
                        .param("descripcion", "Desc 2")
                        .param("organizador", "Org 2")
                        .param("servicios", "Wifi")
                        .param("expositores", "Invitado")
                        .param("destacado", "true")
                        .param("videojuego", "Valorant")
                        .param("pais", "Chile")
                        .param("ciudad", "Valparaíso")
                        .param("modalidad", "Online"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/mis-eventos"));

        ArgumentCaptor<Evento> captor = ArgumentCaptor.forClass(Evento.class);
        verify(client).crearEvento(any(HttpSession.class), captor.capture());

        Evento creado = captor.getValue();
        assertEquals("Wifi", creado.getServicios());
        assertEquals("Invitado", creado.getExpositores());
        assertTrue(creado.isDestacado());
        assertEquals("Valorant", creado.getVideojuego());
        assertEquals("Online", creado.getModalidad());
    }

    @Test
    void deberiaSubirMedia() throws Exception {
        MockMultipartFile archivo = new MockMultipartFile(
                "archivo",
                "foto.png",
                "image/png",
                new byte[] {1, 2, 3});

        mvc.perform(multipart("/mis-eventos/5/media").file(archivo))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/mis-eventos"))
                .andExpect(flash().attribute(
                        "mensaje", "Archivo subido correctamente."));

        verify(client).subirMedia(any(HttpSession.class), eq(5L), any());
    }

    @Test
    void deberiaEliminarMedia() throws Exception {
        mvc.perform(post("/mis-eventos/5/media/9/eliminar"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/mis-eventos"))
                .andExpect(flash().attribute("mensaje", "Archivo eliminado."));

        verify(client).eliminarMedia(any(HttpSession.class), eq(5L), eq(9L));
    }
}
