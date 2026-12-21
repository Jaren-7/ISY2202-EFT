package com.isy2202.duocplay.config;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.jdbi.v3.core.Jdbi;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import com.isy2202.duocplay.security.JwtService;
import com.isy2202.duocplay.security.UsuarioDetailsService;

// PRUEBA DE RUTAS PUBLICAS Y PRIVADAS (API JWT Y PAGINAS THYMELEAF)
@SpringBootTest
@AutoConfigureMockMvc
class SecurityConfigTest {

    @Autowired
    private MockMvc _mvc;

    @Autowired
    private Jdbi _jdbi;

    @Autowired
    private PasswordEncoder _passwordEncoder;

    @Autowired
    private JwtService _jwtService;

    @Autowired
    private UsuarioDetailsService _userDetailsService;

    private int _idEvento;

    @BeforeEach
    void setUp() {
        _jdbi.useHandle(handle -> {
            handle.execute("DELETE FROM DUOCPLAY.PUBLICIDAD");
            handle.execute("DELETE FROM DUOCPLAY.COMENTARIO_EVENTO");
            handle.execute("DELETE FROM DUOCPLAY.EVENTO_MULTIMEDIA");
            handle.execute("DELETE FROM DUOCPLAY.EVENTO");
            handle.execute("DELETE FROM DUOCPLAY.USUARIO");

            // Los 4 usuarios del sistema, uno por cada rol
            insertarUsuario(handle, "admin", "ADMIN");
            insertarUsuario(handle, "organizador", "ORGANIZADOR");
            insertarUsuario(handle, "gamer", "USUARIO");
            insertarUsuario(handle, "empresa", "EMPRESA");

            _idEvento = handle.createUpdate("""
                INSERT INTO DUOCPLAY.EVENTO (NOMBRE, VIDEOJUEGO, CATEGORIA, MODALIDAD, FECHA_INICIO, ESTADO, USUARIO_CREADOR)
                VALUES ('Torneo Valorant', 'Valorant', 'Torneo', 'Online', DATEADD('DAY', 1, CURRENT_TIMESTAMP), 'ACTIVO', 'organizador')
                """)
                .executeAndReturnGeneratedKeys("ID_EVENTO")
                .mapTo(int.class)
                .one();
        });
    }

    private void insertarUsuario(org.jdbi.v3.core.Handle handle, String username, String rol) {
        handle.createUpdate("""
            INSERT INTO DUOCPLAY.USUARIO (NOMBRE, USERNAME, EMAIL, PASSWORD_HASH, ROL, ACTIVO)
            VALUES (:username, :username, :email, :hash, :rol, 'ACTIVO')
            """)
            .bind("username", username)
            .bind("email", username + "@duocplay.cl")
            .bind("hash", _passwordEncoder.encode("Clave123"))
            .bind("rol", rol)
            .execute();
    }

    private String bearer(String username) {
        return "Bearer " + _jwtService.generateToken(_userDetailsService.loadUserByUsername(username));
    }

    // ===== API REST =====

    @Test
    void loginApiRetornaTokenJwtOCodigo401() throws Exception {
        _mvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"admin\",\"password\":\"Clave123\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.tokenType").value("Bearer"))
            .andExpect(jsonPath("$.rol").value("ADMIN"));

        _mvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"admin\",\"password\":\"incorrecta\"}"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void apisPublicasNoRequierenToken() throws Exception {
        _mvc.perform(get("/api/eventos")).andExpect(status().isOk());
        _mvc.perform(get("/api/eventos/" + _idEvento)).andExpect(status().isOk());
        _mvc.perform(get("/api/eventos/" + _idEvento + "/comentarios")).andExpect(status().isOk());

        // Registro publico de usuarios
        _mvc.perform(post("/api/usuarios")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"nombre\":\"Nuevo\",\"username\":\"nuevo\",\"email\":\"nuevo@duocplay.cl\",\"password\":\"Clave123\"}"))
            .andExpect(status().isCreated());
    }

    @Test
    void apisPrivadasSinTokenOConTokenFalsoRetornan401() throws Exception {
        _mvc.perform(post("/api/eventos").contentType(MediaType.APPLICATION_JSON).content("{}"))
            .andExpect(status().isUnauthorized());

        _mvc.perform(get("/api/usuarios").header("Authorization", "Bearer token-falso"))
            .andExpect(status().isUnauthorized());

        _mvc.perform(get("/api/moderacion/comentarios"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void crearEventoPermitidoParaCualquierUsuarioRegistrado() throws Exception {
        String evento = "{\"nombre\":\"LAN Party\",\"videojuego\":\"CS2\",\"categoria\":\"LAN\",\"modalidad\":\"Presencial\"}";

        _mvc.perform(post("/api/eventos").header("Authorization", bearer("gamer"))
                .contentType(MediaType.APPLICATION_JSON).content(evento))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.usuario_creador").value("gamer"));

        _mvc.perform(post("/api/eventos").header("Authorization", bearer("organizador"))
                .contentType(MediaType.APPLICATION_JSON).content(evento))
            .andExpect(status().isCreated());
    }

    @Test
    void loginEntregaRefreshTokenQueSoloSePuedeUsarUnaVez() throws Exception {
        String respuesta = _mvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"gamer\",\"password\":\"Clave123\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.expiresIn").value(1800))
            .andReturn().getResponse().getContentAsString();

        String refresh = com.jayway.jsonpath.JsonPath.read(respuesta, "$.refreshToken");
        String body = "{\"refreshToken\":\"" + refresh + "\"}";

        // El refresh token no sirve como access token
        _mvc.perform(get("/api/usuarios").header("Authorization", "Bearer " + refresh))
            .andExpect(status().isUnauthorized());

        _mvc.perform(post("/api/auth/refresh").contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.accessToken").isNotEmpty());

        // Segundo uso del mismo refresh token: rechazado
        _mvc.perform(post("/api/auth/refresh").contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void usuarioAutenticadoPuedeComentar() throws Exception {
        _mvc.perform(post("/api/eventos/" + _idEvento + "/comentarios").header("Authorization", bearer("gamer"))
                .contentType(MediaType.APPLICATION_JSON).content("{\"contenido\":\"Buen torneo\",\"puntuacion\":5}"))
            .andExpect(status().isCreated());

        // Un segundo comentario del mismo usuario es una regla de negocio: 400 con mensaje, no 500
        _mvc.perform(post("/api/eventos/" + _idEvento + "/comentarios").header("Authorization", bearer("gamer"))
                .contentType(MediaType.APPLICATION_JSON).content("{\"contenido\":\"Otra vez\",\"puntuacion\":4}"))
            .andExpect(status().isBadRequest())
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.error").value("Ya has comentado o puntuado este evento"));
    }

    @Test
    void administracionDeUsuariosYModeracionSoloAdmin() throws Exception {
        _mvc.perform(get("/api/usuarios").header("Authorization", bearer("gamer")))
            .andExpect(status().isForbidden());
        _mvc.perform(get("/api/moderacion/comentarios").header("Authorization", bearer("organizador")))
            .andExpect(status().isForbidden());

        _mvc.perform(get("/api/usuarios").header("Authorization", bearer("admin")))
            .andExpect(status().isOk())
            // La respuesta no expone el hash de la contraseña
            .andExpect(content().string(org.hamcrest.Matchers.not(containsString("password"))));
        _mvc.perform(get("/api/moderacion/comentarios").header("Authorization", bearer("admin")))
            .andExpect(status().isOk());
    }

    @Test
    void adminPuedeOcultarComentarioPorApi() throws Exception {
        int idComentario = _jdbi.withHandle(handle -> handle.createUpdate("""
            INSERT INTO DUOCPLAY.COMENTARIO_EVENTO (ID_EVENTO, USERNAME, CONTENIDO, ESTADO)
            VALUES (:id, 'gamer', 'comentario ofensivo', 'VISIBLE')
            """).bind("id", _idEvento).executeAndReturnGeneratedKeys("ID_COMENTARIO").mapTo(int.class).one());

        _mvc.perform(put("/api/moderacion/comentarios/" + idComentario + "/ocultar").header("Authorization", bearer("admin")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.estado").value("OCULTO"));

        _mvc.perform(get("/api/eventos/" + _idEvento + "/comentarios"))
            .andExpect(content().string(org.hamcrest.Matchers.not(containsString("comentario ofensivo"))));
    }

    // ===== PAGINAS THYMELEAF =====

    @Test
    void paginasPublicasCarganConCabecerasDeSeguridad() throws Exception {
        _mvc.perform(get("/"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("Bienvenido a DUOCPLAY")))
            .andExpect(content().string(containsString("Torneo Valorant")))
            .andExpect(header().string("Content-Security-Policy", containsString("default-src 'self'")))
            .andExpect(header().string("X-Frame-Options", "DENY"));

        _mvc.perform(get("/eventos").param("videojuego", "valorant"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("Torneo Valorant")));

        _mvc.perform(get("/login")).andExpect(status().isOk());
        _mvc.perform(get("/css/style.css")).andExpect(status().isOk());
    }

    @Test
    void paginasPrivadasRedirigenAlLogin() throws Exception {
        _mvc.perform(get("/eventos/" + _idEvento))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/login"));

        _mvc.perform(get("/admin/comentarios"))
            .andExpect(status().is3xxRedirection());
    }

    @Test
    void detalleEventoCargaParaUsuarioAutenticado() throws Exception {
        _mvc.perform(get("/eventos/" + _idEvento).with(user("gamer").roles("USUARIO")))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("Comentarios y valoraciones")));
    }

    @Test
    void moderacionWebSoloAdminYConCsrf() throws Exception {
        _mvc.perform(get("/admin/comentarios").with(user("gamer").roles("USUARIO")))
            .andExpect(status().isForbidden());

        _mvc.perform(get("/admin/comentarios").with(user("admin").roles("ADMIN")))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("Moderación de comentarios")));

        // Formulario sin token CSRF es rechazado
        _mvc.perform(post("/admin/comentarios/1/ocultar").with(user("admin").roles("ADMIN")))
            .andExpect(status().isForbidden());
    }

    @Test
    void loginPorFormulario() throws Exception {
        _mvc.perform(post("/login").param("username", "gamer").param("password", "Clave123").with(csrf()))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/"));

        _mvc.perform(post("/login").param("username", "gamer").param("password", "mala").with(csrf()))
            .andExpect(redirectedUrl("/login?error"));
    }

    // ===== FUNCIONALIDADES EFT =====

    @Test
    void registroWebEsPublicoYCreaUsuarioConCsrf() throws Exception {
        _mvc.perform(get("/registro"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("Crear cuenta")));

        _mvc.perform(post("/registro")
                .param("nombre", "Marca Gamer").param("username", "marca_gamer")
                .param("email", "marca@duocplay.cl").param("password", "Clave123")
                .param("tipo_cuenta", "EMPRESA")
                .with(csrf()))
            .andExpect(redirectedUrl("/login?registrado"));

        // Sin token CSRF el registro es rechazado
        _mvc.perform(post("/registro").param("username", "otro"))
            .andExpect(status().isForbidden());
    }

    @Test
    void perfilYPublicarEventoRequierenSesion() throws Exception {
        _mvc.perform(get("/perfil")).andExpect(redirectedUrl("/login"));
        _mvc.perform(get("/eventos/nuevo")).andExpect(redirectedUrl("/login"));

        _mvc.perform(get("/perfil").with(user("gamer").roles("USUARIO")))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("Opciones de notificación")));

        _mvc.perform(get("/eventos/nuevo").with(user("gamer").roles("USUARIO")))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("Servicios disponibles")));
    }

    @Test
    void usuarioRegistradoPublicaEventoDesdeLaWeb() throws Exception {
        _mvc.perform(post("/eventos/nuevo").with(user("gamer").roles("USUARIO")).with(csrf())
                .param("nombre", "Copa CS2").param("videojuego", "CS2")
                .param("categoria", "Torneo").param("modalidad", "Presencial")
                .param("fecha_inicio", "2027-01-15T18:00")
                .param("direccion", "Av. Concha y Toro 1340")
                .param("estacionamiento", "true"))
            .andExpect(status().is3xxRedirection());

        _mvc.perform(get("/eventos").param("fecha", "2027-01-15"))
            .andExpect(content().string(containsString("Copa CS2")));
    }

    @Test
    void gestionDePublicidadSoloParaEmpresas() throws Exception {
        _mvc.perform(get("/empresa/publicidad").with(user("gamer").roles("USUARIO")))
            .andExpect(status().isForbidden());

        _mvc.perform(get("/empresa/publicidad").with(user("empresa").roles("EMPRESA")))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("Mis marcas y publicidad")));

        _mvc.perform(post("/empresa/publicidad").with(user("empresa").roles("EMPRESA")).with(csrf())
                .param("marca", "HyperGamer").param("seccion", "INICIO")
                .param("id_evento", String.valueOf(_idEvento)))
            .andExpect(redirectedUrl("/empresa/publicidad"));

        // La publicidad aparece en el inicio y la marca en el detalle del evento
        _mvc.perform(get("/")).andExpect(content().string(containsString("HyperGamer")));
        _mvc.perform(get("/eventos/" + _idEvento).with(user("gamer").roles("USUARIO")))
            .andExpect(content().string(containsString("Marcas presentes")));
    }

    @Test
    void apiExigeCsrfSoloAPeticionesQuePuedenFalsificarseDesdeOtroSitio() throws Exception {
        // Formulario enviado desde otro sitio, sin JWT ni token CSRF: rechazado
        _mvc.perform(post("/api/usuarios")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .param("nombre", "Atacante").param("username", "atacante")
                .param("email", "a@duocplay.cl").param("password", "Clave123"))
            .andExpect(status().isForbidden());

        _mvc.perform(post("/api/auth/login").header("Authorization", "Basic abc"))
            .andExpect(status().isForbidden());

        // Archivo multipart con JWT en la cabecera: pasa la seguridad y llega al servicio,
        // que rechaza el formato .txt con 400 (no se guarda ningun archivo)
        _mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                .multipart("/api/eventos/" + _idEvento + "/multimedia")
                .file(new org.springframework.mock.web.MockMultipartFile("archivo", "foto.txt", "text/plain", new byte[] {1}))
                .header("Authorization", bearer("gamer")))
            .andExpect(status().isBadRequest())
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.error").value(org.hamcrest.Matchers.containsString("Formato de archivo no permitido")));
    }
}
