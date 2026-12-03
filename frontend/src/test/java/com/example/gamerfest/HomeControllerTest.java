package com.example.gamerfest;

import java.time.LocalDate;
import java.util.List;

import jakarta.servlet.http.HttpSession;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class HomeControllerTest {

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
                        new HomeController(client, "http://localhost:8081"))
                .setViewResolvers(viewResolver())
                .build();
        mvcConSlash = MockMvcBuilders.standaloneSetup(
                        new HomeController(client, "http://localhost:8081/"))
                .setViewResolvers(viewResolver())
                .build();
    }

    @Test
    void deberiaMostrarSoloEventosVigentes() throws Exception {
        Evento vigente = new Evento();
        vigente.setNombre("Evento futuro");
        vigente.setFecha(LocalDate.now().plusDays(1));

        Evento pasado = new Evento();
        pasado.setNombre("Evento pasado");
        pasado.setFecha(LocalDate.now().minusDays(1));

        when(client.listarEventos()).thenReturn(List.of(vigente, pasado));

        mvc.perform(get("/home"))
                .andExpect(status().isOk())
                .andExpect(view().name("home"))
                .andExpect(model().attribute("eventos", List.of(vigente)));
    }

    @Test
    void deberiaMostrarHomeEnRutaRaiz() throws Exception {
        when(client.listarEventos()).thenReturn(List.of());

        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("home"));
    }

    @Test
    void deberiaMostrarLogin() throws Exception {
        mvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"));
    }

    @Test
    void deberiaMostrarRegistro() throws Exception {
        mvc.perform(get("/registro"))
                .andExpect(status().isOk())
                .andExpect(view().name("registro"));
    }

    @Test
    void deberiaRegistrarUsuarioYRedirigir() throws Exception {
        mvc.perform(post("/registro")
                        .param("nombre", "Ana")
                        .param("email", "ana@test.com")
                        .param("password", "secreta"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?registro"));

        verify(client).registrarUsuario("Ana", "ana@test.com", "secreta");
    }

    @Test
    void deberiaMostrarErrorSiCorreoYaExiste() throws Exception {
        doThrow(HttpClientErrorException.create(
                        HttpStatus.CONFLICT,
                        "Conflict",
                        HttpHeaders.EMPTY,
                        null,
                        null))
                .when(client)
                .registrarUsuario("Ana", "ana@test.com", "secreta");

        mvc.perform(post("/registro")
                        .param("nombre", "Ana")
                        .param("email", "ana@test.com")
                        .param("password", "secreta"))
                .andExpect(status().isOk())
                .andExpect(view().name("registro"))
                .andExpect(model().attribute(
                        "error", "El correo ya está registrado."));
    }

    @Test
    void deberiaMostrarPerfilSinAvatarSiPerfilEsNull() throws Exception {
        when(client.obtenerPerfil(any(HttpSession.class))).thenReturn(null);

        mvc.perform(get("/perfil"))
                .andExpect(status().isOk())
                .andExpect(view().name("perfil"))
                .andExpect(model().attribute("perfil", nullValue()))
                .andExpect(model().attributeDoesNotExist("avatarUrl"));
    }

    @Test
    void deberiaMostrarPerfilConAvatarRelativo() throws Exception {
        PerfilUsuario perfil = new PerfilUsuario("ana@test.com", "Ana");
        perfil.setAvatar("avatars/ana.png");

        when(client.obtenerPerfil(any(HttpSession.class))).thenReturn(perfil);

        mvc.perform(get("/perfil"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("perfil", perfil))
                .andExpect(model().attribute(
                        "avatarUrl", "http://localhost:8081/avatars/ana.png"));
    }

    @Test
    void deberiaResolverAvatarConBaseConSlashYRutasEspeciales() throws Exception {
        PerfilUsuario relativo = new PerfilUsuario("a@test.com", "A");
        relativo.setAvatar("avatars/a.png");
        when(client.obtenerPerfil(any(HttpSession.class))).thenReturn(relativo);

        mvcConSlash.perform(get("/perfil"))
                .andExpect(model().attribute(
                        "avatarUrl", "http://localhost:8081/avatars/a.png"));

        PerfilUsuario absolutoHttps = new PerfilUsuario("b@test.com", "B");
        absolutoHttps.setAvatar("https://cdn.test/b.png");
        when(client.obtenerPerfil(any(HttpSession.class))).thenReturn(absolutoHttps);

        mvc.perform(get("/perfil"))
                .andExpect(model().attribute(
                        "avatarUrl", "https://cdn.test/b.png"));

        PerfilUsuario absolutoHttp = new PerfilUsuario("b2@test.com", "B2");
        absolutoHttp.setAvatar("http://cdn.test/b2.png");
        when(client.obtenerPerfil(any(HttpSession.class))).thenReturn(absolutoHttp);

        mvc.perform(get("/perfil"))
                .andExpect(model().attribute(
                        "avatarUrl", "http://cdn.test/b2.png"));

        PerfilUsuario blank = new PerfilUsuario("c@test.com", "C");
        blank.setAvatar("  ");
        when(client.obtenerPerfil(any(HttpSession.class))).thenReturn(blank);

        mvc.perform(get("/perfil"))
                .andExpect(model().attribute("avatarUrl", nullValue()));

        PerfilUsuario nulo = new PerfilUsuario("d@test.com", "D");
        nulo.setAvatar(null);
        when(client.obtenerPerfil(any(HttpSession.class))).thenReturn(nulo);

        mvc.perform(get("/perfil"))
                .andExpect(model().attribute("avatarUrl", nullValue()));

        PerfilUsuario conSlash = new PerfilUsuario("e@test.com", "E");
        conSlash.setAvatar("/avatars/e.png");
        when(client.obtenerPerfil(any(HttpSession.class))).thenReturn(conSlash);

        mvc.perform(get("/perfil"))
                .andExpect(model().attribute(
                        "avatarUrl", "http://localhost:8081/avatars/e.png"));
    }

    @Test
    void deberiaActualizarPerfil() throws Exception {
        MockMultipartFile avatar = new MockMultipartFile(
                "avatar",
                "avatar.png",
                "image/png",
                new byte[] {1, 2});

        mvc.perform(multipart("/perfil")
                        .file(avatar)
                        .param("nombre", "Ana")
                        .param("nombreUsuario", "ana")
                        .param("juegosFavoritos", "LoL")
                        .param("notificaciones", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/perfil"));

        verify(client).actualizarPerfil(
                any(HttpSession.class),
                eq("Ana"),
                eq("ana"),
                any(),
                eq("LoL"),
                eq(true));
    }

    @Test
    void deberiaActualizarPerfilSinJuegosFavoritos() throws Exception {
        mvc.perform(post("/perfil")
                        .param("nombre", "Ana")
                        .param("nombreUsuario", "ana"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/perfil"));

        verify(client).actualizarPerfil(
                any(HttpSession.class),
                eq("Ana"),
                eq("ana"),
                isNull(),
                eq(""),
                eq(false));
    }

    private static org.hamcrest.Matcher<Object> nullValue() {
        return org.hamcrest.Matchers.nullValue();
    }
}
