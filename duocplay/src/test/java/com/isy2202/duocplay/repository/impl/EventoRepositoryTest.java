package com.isy2202.duocplay.repository.impl;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;

import org.jdbi.v3.core.Jdbi;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;

import com.isy2202.duocplay.model.ComentarioEventoModel;
import com.isy2202.duocplay.model.EventoModel;
import com.isy2202.duocplay.model.EventoMultimediaModel;

class EventoRepositoryTest {

    private EventoRepository _repo;

    @BeforeEach
    void setUp() throws Exception {
        Jdbi jdbi = Jdbi.create("jdbc:h2:mem:evento_repo;MODE=Oracle;DB_CLOSE_DELAY=-1");

        String schema = new ClassPathResource("schema.sql").getContentAsString(StandardCharsets.UTF_8);
        jdbi.useHandle(handle -> handle.createScript(schema).execute());

        _repo = new EventoRepository(jdbi);
    }

    private EventoModel nuevoEvento() {
        EventoModel evento = new EventoModel();
        evento.setNombre("Torneo LoL");
        evento.setVideojuego("League of Legends");
        evento.setCategoria("Torneo");
        evento.setModalidad("Online");
        evento.setEstado(EventoModel.EstadoEvento.ACTIVO);
        evento.setUsuario_creador("admin");
        return evento;
    }

    private ComentarioEventoModel nuevoComentario(int id_evento, String username) {
        ComentarioEventoModel comentario = new ComentarioEventoModel();
        comentario.setId_evento(id_evento);
        comentario.setUsername(username);
        comentario.setContenido("Buen evento");
        comentario.setPuntuacion(5);
        return comentario;
    }

    @Test
    void createSinFechasUsaFechaActualYCamposOpcionalesNulos() {
        int id = _repo.create(nuevoEvento());

        EventoModel creado = _repo.getById(id).orElseThrow();

        assertEquals("Torneo LoL", creado.getNombre());
        assertNotNull(creado.getFecha_inicio());
        assertNull(creado.getFecha_fin());
        assertNull(creado.getDescripcion());
    }

    @Test
    void createConTodosLosCamposLosGuarda() {
        EventoModel evento = nuevoEvento();
        evento.setDescripcion("Descripcion");
        evento.setUbicacion("Santiago");
        evento.setUrl_evento("https://duocplay.cl");
        evento.setFecha_inicio(LocalDateTime.of(2026, 12, 20, 18, 0));
        evento.setFecha_fin(LocalDateTime.of(2026, 12, 20, 22, 0));

        int id = _repo.create(evento);
        EventoModel creado = _repo.getById(id).orElseThrow();

        assertEquals("Santiago", creado.getUbicacion());
        assertEquals(LocalDateTime.of(2026, 12, 20, 22, 0), creado.getFecha_fin());
    }

    @Test
    void getAllRetornaEventos() {
        _repo.create(nuevoEvento());
        _repo.create(nuevoEvento());

        assertEquals(2, _repo.getAll().size());
    }

    @Test
    void updateModificaEventoConYSinFechaFin() {
        int id = _repo.create(nuevoEvento());
        EventoModel evento = _repo.getById(id).orElseThrow();

        evento.setNombre("Torneo Valorant");
        evento.setFecha_fin(LocalDateTime.of(2026, 12, 21, 20, 0));
        assertEquals(1, _repo.update(evento));

        evento.setFecha_fin(null);
        assertEquals(1, _repo.update(evento));

        EventoModel actualizado = _repo.getById(id).orElseThrow();
        assertEquals("Torneo Valorant", actualizado.getNombre());
        assertNull(actualizado.getFecha_fin());
    }

    @Test
    void desactivateCambiaEstadoAInactivo() {
        int id = _repo.create(nuevoEvento());

        assertEquals(1, _repo.desactivate(id));
        assertEquals(EventoModel.EstadoEvento.INACTIVO, _repo.getById(id).orElseThrow().getEstado());
    }

    @Test
    void multimediaSeGuardaYSeConsultaPorEvento() {
        int id_evento = _repo.create(nuevoEvento());

        EventoMultimediaModel multimedia = new EventoMultimediaModel();
        multimedia.setId_evento(id_evento);
        multimedia.setTipo("IMAGEN");
        multimedia.setRuta("/img/eventos/foto.jpg");

        int id_multimedia = _repo.createMultimedia(multimedia);

        assertEquals("IMAGEN", _repo.getMultimediaById(id_multimedia).orElseThrow().getTipo());
        assertEquals(1, _repo.getMultimediaByEvento(id_evento).size());
    }

    @Test
    void comentarioSeGuardaVisibleYSeBuscaPorUsuario() {
        int id_evento = _repo.create(nuevoEvento());

        int id_comentario = _repo.createComentarioEvento(nuevoComentario(id_evento, "gamer1"));

        ComentarioEventoModel guardado = _repo.getComentarioEventoById(id_comentario).orElseThrow();
        assertEquals(ComentarioEventoModel.EstadoComentario.VISIBLE, guardado.getEstado());
        assertTrue(_repo.getComentarioEventoByUsuario(id_evento, "gamer1").isPresent());
    }

    @Test
    void comentarioOcultoNoApareceEnListadoPublicoPeroSiEnModeracion() {
        int id_evento = _repo.create(nuevoEvento());
        int id_visible = _repo.createComentarioEvento(nuevoComentario(id_evento, "gamer1"));
        int id_oculto = _repo.createComentarioEvento(nuevoComentario(id_evento, "gamer2"));

        assertEquals(1, _repo.updateEstadoComentario(id_oculto, ComentarioEventoModel.EstadoComentario.OCULTO));

        List<ComentarioEventoModel> publicos = _repo.getComentariosEvento(id_evento);
        assertEquals(1, publicos.size());
        assertEquals(id_visible, publicos.get(0).getId_comentario());

        assertEquals(2, _repo.getAllComentarios().size());
    }

    @Test
    void createYUpdateGuardanDetalleYServiciosDelEvento() {
        EventoModel evento = nuevoEvento();
        evento.setDireccion("Av. Siempre Viva 123");
        evento.setOrganizadores("Duoc UC");
        evento.setExpositores("Equipo profesional");
        evento.setEstacionamiento(true);
        evento.setComida(true);

        int id = _repo.create(evento);
        EventoModel creado = _repo.getById(id).orElseThrow();

        assertEquals("Av. Siempre Viva 123", creado.getDireccion());
        assertEquals("Duoc UC", creado.getOrganizadores());
        assertTrue(creado.isEstacionamiento());
        assertTrue(creado.isComida());
        assertFalse(creado.isLocomocion());
        assertFalse(creado.isAlojamiento());

        creado.setLocomocion(true);
        creado.setAlojamiento(true);
        creado.setEstacionamiento(false);
        creado.setExpositores(null);
        _repo.update(creado);

        EventoModel actualizado = _repo.getById(id).orElseThrow();
        assertTrue(actualizado.isLocomocion());
        assertTrue(actualizado.isAlojamiento());
        assertFalse(actualizado.isEstacionamiento());
        assertNull(actualizado.getExpositores());
    }

    @Test
    void getDestacadosOrdenaPorPromedioYExcluyeInactivosYOcultos() {
        int bueno = _repo.create(nuevoEvento());
        int regular = _repo.create(nuevoEvento());
        int inactivo = _repo.create(nuevoEvento());
        int sinPuntuar = _repo.create(nuevoEvento());

        _repo.createComentarioEvento(nuevoComentario(bueno, "a"));

        ComentarioEventoModel tres = nuevoComentario(regular, "a");
        tres.setPuntuacion(3);
        _repo.createComentarioEvento(tres);

        _repo.createComentarioEvento(nuevoComentario(inactivo, "a"));
        _repo.desactivate(inactivo);

        // Un comentario oculto por moderacion no cuenta para el promedio
        int oculto = _repo.createComentarioEvento(nuevoComentario(regular, "b"));
        _repo.updateEstadoComentario(oculto, ComentarioEventoModel.EstadoComentario.OCULTO);

        List<EventoModel> destacados = _repo.getDestacados();

        assertEquals(2, destacados.size());
        assertEquals(bueno, destacados.get(0).getId_evento());
        assertEquals(regular, destacados.get(1).getId_evento());
        assertTrue(destacados.stream().noneMatch(e -> e.getId_evento() == sinPuntuar));
    }
}
