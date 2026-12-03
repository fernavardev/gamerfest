package com.example.gamerfest;

import java.time.LocalDate;
import java.util.List;

import jakarta.servlet.http.HttpSession;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class EventoControllerTest {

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
                        new EventoController(client, "http://localhost:8081"))
                .setViewResolvers(viewResolver())
                .build();
        mvcConSlash = MockMvcBuilders.standaloneSetup(
                        new EventoController(client, "http://localhost:8081/"))
                .setViewResolvers(viewResolver())
                .build();
    }

    private Authentication autenticado(String email) {
        return new UsernamePasswordAuthenticationToken(
                email,
                "n/a",
                AuthorityUtils.createAuthorityList("ROLE_USER"));
    }

    private Evento eventoBase() {
        Evento evento = new Evento();
        evento.setId(1L);
        evento.setNombre("GamerFest");
        evento.setPublicadorEmail("dueno@test.com");
        return evento;
    }

    @Test
    void deberiaMostrarEventosFiltradosPorNombre() throws Exception {
        Evento evento = new Evento();
        evento.setNombre("GamerFest Test");
        List<Evento> eventos = List.of(evento);

        when(client.listarEventos(
                "GamerFest", null, null, null, null, null, null))
                .thenReturn(eventos);

        mvc.perform(get("/eventos").param("nombre", "GamerFest"))
                .andExpect(status().isOk())
                .andExpect(view().name("eventos"))
                .andExpect(model().attribute("eventos", eventos))
                .andExpect(model().attribute("nombre", "GamerFest"));
    }

    @Test
    void deberiaMostrarEventosConTodosLosFiltros() throws Exception {
        LocalDate fecha = LocalDate.of(2026, 6, 1);
        when(client.listarEventos(
                "GF", "LoL", "Torneo", "Chile", "Santiago", fecha, "Online"))
                .thenReturn(List.of());

        mvc.perform(get("/eventos")
                        .param("nombre", "GF")
                        .param("videojuego", "LoL")
                        .param("categoria", "Torneo")
                        .param("pais", "Chile")
                        .param("ciudad", "Santiago")
                        .param("fecha", "2026-06-01")
                        .param("modalidad", "Online"))
                .andExpect(status().isOk())
                .andExpect(view().name("eventos"))
                .andExpect(model().attribute("videojuego", "LoL"))
                .andExpect(model().attribute("categoria", "Torneo"))
                .andExpect(model().attribute("pais", "Chile"))
                .andExpect(model().attribute("ciudad", "Santiago"))
                .andExpect(model().attribute("fecha", fecha))
                .andExpect(model().attribute("modalidad", "Online"));
    }

    @Test
    void deberiaRedirigirSiEventoNoExiste() throws Exception {
        when(client.buscarEventoPorId(any(HttpSession.class), eq(99L)))
                .thenReturn(null);

        mvc.perform(get("/eventos/99"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/eventos"));
    }

    @Test
    void deberiaMostrarDetalleSinPromedioNiDueno() throws Exception {
        Evento evento = eventoBase();
        evento.setPublicadorEmail(null);

        EventoMedia mediaRelativa = new EventoMedia();
        mediaRelativa.setRuta("uploads/a.png");
        EventoMedia mediaHttp = new EventoMedia();
        mediaHttp.setRuta("http://cdn.test/b.png");
        EventoMedia mediaHttps = new EventoMedia();
        mediaHttps.setRuta("https://cdn.test/c.png");
        EventoMedia mediaBlank = new EventoMedia();
        mediaBlank.setRuta("  ");
        EventoMedia mediaNull = new EventoMedia();
        mediaNull.setRuta(null);
        EventoMedia mediaConSlash = new EventoMedia();
        mediaConSlash.setRuta("/uploads/d.png");

        when(client.buscarEventoPorId(any(HttpSession.class), eq(1L)))
                .thenReturn(evento);
        when(client.listarMedia(any(HttpSession.class), eq(1L)))
                .thenReturn(List.of(
                        mediaRelativa,
                        mediaHttp,
                        mediaHttps,
                        mediaBlank,
                        mediaNull,
                        mediaConSlash));
        when(client.listarComentarios(any(HttpSession.class), eq(1L)))
                .thenReturn(List.of());

        mvc.perform(get("/eventos/1").principal(autenticado("alguien@test.com")))
                .andExpect(status().isOk())
                .andExpect(view().name("detalle-evento"))
                .andExpect(model().attribute("evento", evento))
                .andExpect(model().attribute("promedioValoracion", nullValue()))
                .andExpect(model().attribute("esDueno", false))
                .andExpect(model().attribute("compartir", nullValue()))
                .andExpect(result -> {
                    @SuppressWarnings("unchecked")
                    List<EventoMediaVista> mediaModel =
                            (List<EventoMediaVista>) result.getModelAndView()
                                    .getModel()
                                    .get("media");
                    assertEquals(
                            "http://localhost:8081/uploads/a.png",
                            mediaModel.get(0).url());
                    assertEquals("http://cdn.test/b.png", mediaModel.get(1).url());
                    assertEquals("https://cdn.test/c.png", mediaModel.get(2).url());
                    assertNull(mediaModel.get(3).url());
                    assertNull(mediaModel.get(4).url());
                    assertEquals(
                            "http://localhost:8081/uploads/d.png",
                            mediaModel.get(5).url());
                });

        verify(client, never()).obtenerEnlacesCompartir(any(), any());
    }

    @Test
    void deberiaCalcularPromedioYMarcarDueno() throws Exception {
        Evento evento = eventoBase();

        ComentarioEvento c1 = new ComentarioEvento();
        c1.setValoracion(5);
        ComentarioEvento c2 = new ComentarioEvento();
        c2.setValoracion(4);

        EnlacesCompartir enlaces = new EnlacesCompartir();
        enlaces.setWebUrl("https://share.test");

        when(client.buscarEventoPorId(any(HttpSession.class), eq(1L)))
                .thenReturn(evento);
        when(client.listarMedia(any(HttpSession.class), eq(1L)))
                .thenReturn(List.of());
        when(client.listarComentarios(any(HttpSession.class), eq(1L)))
                .thenReturn(List.of(c1, c2));
        when(client.obtenerEnlacesCompartir(any(HttpSession.class), eq(1L)))
                .thenReturn(enlaces);

        mvc.perform(get("/eventos/1").principal(autenticado("DUENO@test.com")))
                .andExpect(status().isOk())
                .andExpect(view().name("detalle-evento"))
                .andExpect(model().attribute("promedioValoracion", 4.5))
                .andExpect(model().attribute("esDueno", true))
                .andExpect(model().attribute("compartir", enlaces));

        verify(client).obtenerEnlacesCompartir(any(HttpSession.class), eq(1L));
    }

    @Test
    void deberiaNoSerDuenoSiEmailNoCoincide() throws Exception {
        Evento evento = eventoBase();

        when(client.buscarEventoPorId(any(HttpSession.class), eq(1L)))
                .thenReturn(evento);
        when(client.listarMedia(any(HttpSession.class), eq(1L)))
                .thenReturn(List.of());
        when(client.listarComentarios(any(HttpSession.class), eq(1L)))
                .thenReturn(List.of());

        mvc.perform(get("/eventos/1").principal(autenticado("otro@test.com")))
                .andExpect(model().attribute("esDueno", false));

        verify(client, never()).obtenerEnlacesCompartir(any(), any());
    }

    @Test
    void deberiaNoSerDuenoSiNoEstaAutenticado() throws Exception {
        Evento evento = eventoBase();
        Authentication noAuth = new UsernamePasswordAuthenticationToken(
                "dueno@test.com", "n/a");

        when(client.buscarEventoPorId(any(HttpSession.class), eq(1L)))
                .thenReturn(evento);
        when(client.listarMedia(any(HttpSession.class), eq(1L)))
                .thenReturn(List.of());
        when(client.listarComentarios(any(HttpSession.class), eq(1L)))
                .thenReturn(List.of());

        mvc.perform(get("/eventos/1").principal(noAuth))
                .andExpect(model().attribute("esDueno", false));
    }

    @Test
    void deberiaConstruirUrlPublicaConBaseConSlashFinal() throws Exception {
        Evento evento = eventoBase();
        evento.setPublicadorEmail(null);

        EventoMedia media = new EventoMedia();
        media.setRuta("uploads/foto.png");

        when(client.buscarEventoPorId(any(HttpSession.class), eq(1L)))
                .thenReturn(evento);
        when(client.listarMedia(any(HttpSession.class), eq(1L)))
                .thenReturn(List.of(media));
        when(client.listarComentarios(any(HttpSession.class), eq(1L)))
                .thenReturn(List.of());

        mvcConSlash.perform(get("/eventos/1"))
                .andExpect(status().isOk())
                .andExpect(result -> {
                    @SuppressWarnings("unchecked")
                    List<EventoMediaVista> mediaModel =
                            (List<EventoMediaVista>) result.getModelAndView()
                                    .getModel()
                                    .get("media");
                    assertEquals(
                            "http://localhost:8081/uploads/foto.png",
                            mediaModel.get(0).url());
                });
    }

    @Test
    void deberiaPublicarComentario() throws Exception {
        mvc.perform(post("/eventos/1/comentarios")
                        .param("texto", "Muy bueno")
                        .param("valoracion", "5"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/eventos/1"))
                .andExpect(flash().attribute("mensaje", "Comentario publicado."));

        verify(client).agregarComentario(
                any(HttpSession.class), eq(1L), eq("Muy bueno"), eq(5));
    }

    private static org.hamcrest.Matcher<Object> nullValue() {
        return org.hamcrest.Matchers.nullValue();
    }
}
