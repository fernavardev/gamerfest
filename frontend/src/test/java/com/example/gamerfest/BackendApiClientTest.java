package com.example.gamerfest;

import java.time.LocalDate;
import java.util.List;

import jakarta.servlet.http.HttpSession;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class BackendApiClientTest {

    private static final String BASE_URL = "http://localhost:8081";

    private MockRestServiceServer server;
    private BackendApiClient client;
    private TokenStore tokenStore;
    private MockHttpSession session;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        tokenStore = new TokenStore();
        client = new BackendApiClient(builder, BASE_URL, tokenStore);
        session = new MockHttpSession();
        tokenStore.save(session, "token-test");
    }

    @Test
    void deberiaObtenerTokenYRolDesdeBackend() {
        server.expect(requestTo(BASE_URL + "/login"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().json(
                        "{\"username\":\"usuario\",\"password\":\"password-test\"}"))
                .andRespond(withSuccess(
                        "{\"token\":\"token-test\",\"rol\":\"ADMIN\"}",
                        MediaType.APPLICATION_JSON));

        LoginResponse respuesta = client.login("usuario", "password-test");

        assertEquals("token-test", respuesta.token());
        assertEquals("ADMIN", respuesta.rol());
        server.verify();
    }

    @Test
    void deberiaAceptarRolUserEnLogin() {
        server.expect(requestTo(BASE_URL + "/login"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess(
                        "{\"token\":\"token-user\",\"rol\":\"USER\"}",
                        MediaType.APPLICATION_JSON));

        LoginResponse respuesta = client.login("usuario", "clave");

        assertEquals("USER", respuesta.rol());
        server.verify();
    }

    @Test
    void deberiaFallarSiLoginNoDevuelveToken() {
        server.expect(requestTo(BASE_URL + "/login"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess(
                        "{\"token\":null,\"rol\":\"USER\"}",
                        MediaType.APPLICATION_JSON));

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> client.login("usuario", "clave"));

        assertTrue(ex.getMessage().contains("token JWT"));
        server.verify();
    }

    @Test
    void deberiaFallarSiLoginDevuelveBodyVacio() {
        server.expect(requestTo(BASE_URL + "/login"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("", MediaType.APPLICATION_JSON));

        assertThrows(
                IllegalStateException.class,
                () -> client.login("usuario", "clave"));
        server.verify();
    }

    @Test
    void deberiaFallarSiLoginDevuelveRolInvalido() {
        server.expect(requestTo(BASE_URL + "/login"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess(
                        "{\"token\":\"token-test\",\"rol\":\"INVITADO\"}",
                        MediaType.APPLICATION_JSON));

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> client.login("usuario", "clave"));

        assertTrue(ex.getMessage().contains("rol no válido"));
        server.verify();
    }

    @Test
    void deberiaListarEventosSinFiltros() {
        server.expect(requestTo(BASE_URL + "/api/eventos"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(
                        "[{\"nombre\":\"Evento 1\"}]",
                        MediaType.APPLICATION_JSON));

        List<Evento> eventos = client.listarEventos();

        assertEquals(1, eventos.size());
        assertEquals("Evento 1", eventos.get(0).getNombre());
        server.verify();
    }

    @Test
    void deberiaListarEventosConTodosLosFiltros() {
        LocalDate fecha = LocalDate.of(2026, 5, 1);
        String expectedUri = BASE_URL
                + "/api/eventos?nombre=GamerFest&videojuego=LoL"
                + "&categoria=Torneo&pais=Chile&ciudad=Santiago"
                + "&fecha=2026-05-01&modalidad=Presencial";

        server.expect(requestTo(expectedUri))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(
                        "[{\"nombre\":\"GamerFest\"}]",
                        MediaType.APPLICATION_JSON));

        List<Evento> eventos = client.listarEventos(
                " GamerFest ",
                " LoL ",
                " Torneo ",
                " Chile ",
                " Santiago ",
                fecha,
                " Presencial ");

        assertEquals(1, eventos.size());
        server.verify();
    }

    @Test
    void deberiaIgnorarFiltrosEnBlancoAlListarEventos() {
        server.expect(requestTo(BASE_URL + "/api/eventos"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("[]", MediaType.APPLICATION_JSON));

        List<Evento> eventos = client.listarEventos(
                "  ", "", " ", "  ", "   ", null, "");

        assertTrue(eventos.isEmpty());
        server.verify();
    }

    @Test
    void deberiaDevolverListaVaciaSiListarEventosRecibeNull() {
        server.expect(requestTo(BASE_URL + "/api/eventos"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("null", MediaType.APPLICATION_JSON));

        assertTrue(client.listarEventos().isEmpty());
        server.verify();
    }

    @Test
    void deberiaBuscarEventoPorId() {
        server.expect(requestTo(BASE_URL + "/api/eventos/5"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("Authorization", "Bearer token-test"))
                .andRespond(withSuccess(
                        "{\"id\":5,\"nombre\":\"Detalle\"}",
                        MediaType.APPLICATION_JSON));

        Evento evento = client.buscarEventoPorId(session, 5L);

        assertEquals(5L, evento.getId());
        assertEquals("Detalle", evento.getNombre());
        server.verify();
    }

    @Test
    void deberiaDevolverNullSiEventoNoExiste() {
        server.expect(requestTo(BASE_URL + "/api/eventos/99"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));

        assertNull(client.buscarEventoPorId(session, 99L));
        server.verify();
    }

    @Test
    void deberiaRegistrarUsuario() {
        server.expect(requestTo(BASE_URL + "/registro"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().json(
                        "{\"nombre\":\"Ana\",\"email\":\"ana@test.com\",\"password\":\"secreta\"}"))
                .andRespond(withSuccess());

        client.registrarUsuario("Ana", "ana@test.com", "secreta");
        server.verify();
    }

    @Test
    void deberiaObtenerPerfil() {
        server.expect(requestTo(BASE_URL + "/api/perfil"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("Authorization", "Bearer token-test"))
                .andRespond(withSuccess(
                        "{\"email\":\"ana@test.com\",\"nombre\":\"Ana\"}",
                        MediaType.APPLICATION_JSON));

        PerfilUsuario perfil = client.obtenerPerfil(session);

        assertEquals("ana@test.com", perfil.getEmail());
        assertEquals("Ana", perfil.getNombre());
        server.verify();
    }

    @Test
    void deberiaListarMisEventos() {
        server.expect(requestTo(BASE_URL + "/api/eventos/mios"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("Authorization", "Bearer token-test"))
                .andRespond(withSuccess(
                        "[{\"nombre\":\"Mio\"}]",
                        MediaType.APPLICATION_JSON));

        List<Evento> eventos = client.listarMisEventos(session);

        assertEquals(1, eventos.size());
        server.verify();
    }

    @Test
    void deberiaDevolverListaVaciaSiMisEventosEsNull() {
        server.expect(requestTo(BASE_URL + "/api/eventos/mios"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("null", MediaType.APPLICATION_JSON));

        assertTrue(client.listarMisEventos(session).isEmpty());
        server.verify();
    }

    @Test
    void deberiaCrearEvento() {
        Evento evento = new Evento();
        evento.setNombre("Nuevo");

        server.expect(requestTo(BASE_URL + "/api/eventos"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer token-test"))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andRespond(withSuccess(
                        "{\"id\":10,\"nombre\":\"Nuevo\"}",
                        MediaType.APPLICATION_JSON));

        Evento creado = client.crearEvento(session, evento);

        assertEquals(10L, creado.getId());
        assertEquals("Nuevo", creado.getNombre());
        server.verify();
    }

    @Test
    void deberiaListarMedia() {
        server.expect(requestTo(BASE_URL + "/api/eventos/3/media"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("Authorization", "Bearer token-test"))
                .andRespond(withSuccess(
                        "[{\"id\":1,\"ruta\":\"/uploads/a.png\",\"nombreOriginal\":\"a.png\",\"contentType\":\"image/png\"}]",
                        MediaType.APPLICATION_JSON));

        List<EventoMedia> media = client.listarMedia(session, 3L);

        assertEquals(1, media.size());
        assertEquals(1L, media.get(0).getId());
        server.verify();
    }

    @Test
    void deberiaDevolverListaVaciaSiMediaEsNull() {
        server.expect(requestTo(BASE_URL + "/api/eventos/3/media"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("null", MediaType.APPLICATION_JSON));

        assertTrue(client.listarMedia(session, 3L).isEmpty());
        server.verify();
    }

    @Test
    void deberiaSubirMedia() {
        MockMultipartFile archivo = new MockMultipartFile(
                "archivo",
                "foto.png",
                "image/png",
                new byte[] {1, 2, 3});

        server.expect(requestTo(BASE_URL + "/api/eventos/3/media"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer token-test"))
                .andRespond(withSuccess(
                        "{\"id\":7,\"ruta\":\"/uploads/foto.png\",\"nombreOriginal\":\"foto.png\",\"contentType\":\"image/png\"}",
                        MediaType.APPLICATION_JSON));

        EventoMedia media = client.subirMedia(session, 3L, archivo);

        assertEquals(7L, media.getId());
        assertEquals("foto.png", media.getNombreOriginal());
        server.verify();
    }

    @Test
    void deberiaFallarSiNoPuedeLeerArchivoDeMedia() {
        MultipartFile archivo = archivoQueFallaAlLeer();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> client.subirMedia(session, 3L, archivo));

        assertTrue(ex.getMessage().contains("archivo de media"));
        assertInstanceOf(java.io.IOException.class, ex.getCause());
    }

    @Test
    void deberiaEliminarMedia() {
        server.expect(requestTo(BASE_URL + "/api/eventos/3/media/7"))
                .andExpect(method(HttpMethod.DELETE))
                .andExpect(header("Authorization", "Bearer token-test"))
                .andRespond(withSuccess());

        client.eliminarMedia(session, 3L, 7L);
        server.verify();
    }

    @Test
    void deberiaListarComentarios() {
        server.expect(requestTo(BASE_URL + "/api/eventos/3/comentarios"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("Authorization", "Bearer token-test"))
                .andRespond(withSuccess(
                        "[{\"id\":1,\"texto\":\"Bueno\",\"valoracion\":5}]",
                        MediaType.APPLICATION_JSON));

        List<ComentarioEvento> comentarios =
                client.listarComentarios(session, 3L);

        assertEquals(1, comentarios.size());
        assertEquals("Bueno", comentarios.get(0).getTexto());
        server.verify();
    }

    @Test
    void deberiaDevolverListaVaciaSiComentariosEsNull() {
        server.expect(requestTo(BASE_URL + "/api/eventos/3/comentarios"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("null", MediaType.APPLICATION_JSON));

        assertTrue(client.listarComentarios(session, 3L).isEmpty());
        server.verify();
    }

    @Test
    void deberiaAgregarComentario() {
        server.expect(requestTo(BASE_URL + "/api/eventos/3/comentarios"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer token-test"))
                .andExpect(content().json(
                        "{\"texto\":\"Excelente\",\"valoracion\":4}"))
                .andRespond(withSuccess(
                        "{\"id\":2,\"texto\":\"Excelente\",\"valoracion\":4}",
                        MediaType.APPLICATION_JSON));

        ComentarioEvento comentario =
                client.agregarComentario(session, 3L, "Excelente", 4);

        assertEquals(2L, comentario.getId());
        assertEquals(4, comentario.getValoracion());
        server.verify();
    }

    @Test
    void deberiaObtenerEnlacesCompartir() {
        server.expect(requestTo(BASE_URL + "/api/eventos/3/compartir"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("Authorization", "Bearer token-test"))
                .andRespond(withSuccess(
                        "{\"webUrl\":\"https://ejemplo.com\",\"twitter\":\"t\",\"facebook\":\"f\",\"whatsapp\":\"w\"}",
                        MediaType.APPLICATION_JSON));

        EnlacesCompartir enlaces =
                client.obtenerEnlacesCompartir(session, 3L);

        assertEquals("https://ejemplo.com", enlaces.getWebUrl());
        assertEquals("t", enlaces.getTwitter());
        server.verify();
    }

    @Test
    void deberiaActualizarPerfilSinAvatar() {
        server.expect(requestTo(BASE_URL + "/api/perfil"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer token-test"))
                .andRespond(withSuccess());

        client.actualizarPerfil(
                session, "Ana", "ana", null, null, true);

        server.verify();
    }

    @Test
    void deberiaActualizarPerfilConAvatarVacio() {
        MockMultipartFile avatarVacio = new MockMultipartFile(
                "avatar", "vacio.png", "image/png", new byte[0]);

        server.expect(requestTo(BASE_URL + "/api/perfil"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer token-test"))
                .andRespond(withSuccess());

        client.actualizarPerfil(
                session, "Ana", "ana", avatarVacio, "LoL", false);

        server.verify();
    }

    @Test
    void deberiaActualizarPerfilConAvatar() {
        MockMultipartFile avatar = new MockMultipartFile(
                "avatar",
                "avatar.png",
                "image/png",
                new byte[] {9, 8, 7});

        server.expect(requestTo(BASE_URL + "/api/perfil"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer token-test"))
                .andRespond(withSuccess());

        client.actualizarPerfil(
                session, "Ana", "ana", avatar, "LoL", true);

        server.verify();
    }

    @Test
    void deberiaFallarSiNoPuedeLeerAvatar() {
        MultipartFile avatar = archivoQueFallaAlLeer();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> client.actualizarPerfil(
                        session, "Ana", "ana", avatar, "LoL", true));

        assertTrue(ex.getMessage().contains("archivo de avatar"));
        assertInstanceOf(java.io.IOException.class, ex.getCause());
    }

    private static MultipartFile archivoQueFallaAlLeer() {
        return new MultipartFile() {
            @Override
            public String getName() {
                return "archivo";
            }

            @Override
            public String getOriginalFilename() {
                return "roto.bin";
            }

            @Override
            public String getContentType() {
                return "application/octet-stream";
            }

            @Override
            public boolean isEmpty() {
                return false;
            }

            @Override
            public long getSize() {
                return 1L;
            }

            @Override
            public byte[] getBytes() throws java.io.IOException {
                throw new java.io.IOException("io");
            }

            @Override
            public java.io.InputStream getInputStream() throws java.io.IOException {
                throw new java.io.IOException("io");
            }

            @Override
            public void transferTo(java.io.File dest) throws java.io.IOException {
                throw new java.io.IOException("io");
            }
        };
    }

    @Test
    void deberiaListarUsuarios() {
        server.expect(requestTo(BASE_URL + "/api/admin/usuarios"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("Authorization", "Bearer token-test"))
                .andRespond(withSuccess(
                        "[{\"id\":1,\"username\":\"ana\",\"rol\":\"USER\"}]",
                        MediaType.APPLICATION_JSON));

        List<UsuarioResumen> usuarios = client.listarUsuarios(session);

        assertEquals(1, usuarios.size());
        assertEquals("ana", usuarios.get(0).username());
        server.verify();
    }

    @Test
    void deberiaDevolverListaVaciaSiUsuariosEsNull() {
        server.expect(requestTo(BASE_URL + "/api/admin/usuarios"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("null", MediaType.APPLICATION_JSON));

        assertTrue(client.listarUsuarios(session).isEmpty());
        server.verify();
    }

    @Test
    void deberiaCambiarRol() {
        server.expect(requestTo(BASE_URL + "/api/admin/usuarios/1/rol"))
                .andExpect(method(HttpMethod.PATCH))
                .andExpect(header("Authorization", "Bearer token-test"))
                .andExpect(content().json("{\"rol\":\"ADMIN\"}"))
                .andRespond(withSuccess());

        client.cambiarRol(session, 1L, "ADMIN");
        server.verify();
    }

    @Test
    void deberiaEliminarComentarioOfensivo() {
        server.expect(requestTo(
                        BASE_URL + "/api/admin/eventos/1/comentarios/2"))
                .andExpect(method(HttpMethod.DELETE))
                .andExpect(header("Authorization", "Bearer token-test"))
                .andRespond(withSuccess());

        client.eliminarComentarioOfensivo(session, 1L, 2L);
        server.verify();
    }

    @Test
    void deberiaUsarSesionAlRequerirToken() {
        HttpSession sinToken = new MockHttpSession();

        assertThrows(
                org.springframework.security.authentication.AuthenticationCredentialsNotFoundException.class,
                () -> client.obtenerPerfil(sinToken));
    }
}
