package com.example.gamerfest;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.web.FilterChainProxy;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ModeracionSecurityTest {

    private static final String ENDPOINT =
            "/api/admin/eventos/999999/comentarios/999999";

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private FilterChainProxy securityFilterChain;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    private MockMvc mvc;

    @BeforeEach
    void configurar() {
        mvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(securityFilterChain)
                .build();
    }

    private String generarToken(String username, String rol) {
        Usuario usuario = usuarioRepository.save(
                new Usuario(username, "hash-test", rol));

        return jwtService.generarToken(usuario);
    }

    @Test
    void deberiaPermitirModeracionAAdministrador() throws Exception {
        String token = generarToken("moderador-test", "ADMIN");

        mvc.perform(delete(ENDPOINT)
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    @Test
    void deberiaImpedirModeracionAUsuarioNormal() throws Exception {
        String token = generarToken("usuario-moderacion-test", "USER");

        mvc.perform(delete(ENDPOINT)
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void deberiaImpedirModeracionSinAutenticacion() throws Exception {
        mvc.perform(delete(ENDPOINT))
                .andExpect(resultado -> {
                    int codigo = resultado.getResponse().getStatus();
                    assertTrue(codigo == 401 || codigo == 403);
                });
    }

    @Test
    void deberiaImpedirModeracionConTokenInvalido() throws Exception {
        mvc.perform(delete(ENDPOINT)
                .header("Authorization", "Bearer token-invalido"))
                .andExpect(resultado -> {
                    int codigo = resultado.getResponse().getStatus();
                    assertTrue(codigo == 401 || codigo == 403);
                });
    }

    @Autowired
    private EventoRepository eventoRepository;

    @Autowired
    private ComentarioEventoRepository comentarioRepository;

    @Test
    void deberiaEliminarComentarioDeLaBaseDeDatosComoAdministrador()
            throws Exception {

        Evento evento = eventoRepository.findAll()
                .stream()
                .findFirst()
                .orElseThrow();

        ComentarioEvento comentario = comentarioRepository.saveAndFlush(
                new ComentarioEvento(
                        evento,
                        "autor@test.cl",
                        "Comentario para moderar",
                        3));

        Long comentarioId = comentario.getId();

        String endpoint = "/api/admin/eventos/"
                + evento.getId()
                + "/comentarios/"
                + comentarioId;

        String tokenUsuario = generarToken(
                "usuario-eliminacion-test", "USER");

        mvc.perform(delete(endpoint)
                .header("Authorization", "Bearer " + tokenUsuario))
                .andExpect(status().isForbidden());

        assertTrue(comentarioRepository.existsById(comentarioId));

        String tokenAdmin = generarToken(
                "admin-eliminacion-test", "ADMIN");

        mvc.perform(delete(endpoint)
                .header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isNoContent());

        comentarioRepository.flush();

        assertTrue(!comentarioRepository.existsById(comentarioId));
    }

}