package com.isy2202.duocplay.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import com.isy2202.duocplay.dto.request.ComentarioEventoRequestDTO;
import com.isy2202.duocplay.dto.request.EventoRequestDTO;
import com.isy2202.duocplay.dto.response.ComentarioEventoResponseDTO;
import com.isy2202.duocplay.dto.response.EventoMultimediaResponseDTO;
import com.isy2202.duocplay.dto.response.EventoResponseDTO;
import com.isy2202.duocplay.mapper.EventoMapper;
import com.isy2202.duocplay.model.ComentarioEventoModel;
import com.isy2202.duocplay.model.EventoModel;
import com.isy2202.duocplay.model.EventoMultimediaModel;
import com.isy2202.duocplay.repository.interfaces.IEventoRepository;

@ExtendWith(MockitoExtension.class)
class EventoServiceTest {

    @Mock
    private IEventoRepository _repo;

    private EventoService _service;

    // Archivos creados por las pruebas de multimedia, se eliminan al terminar
    private final List<Path> _archivosCreados = new ArrayList<>();

    @BeforeEach
    void setUp() {
        _service = new EventoService(_repo, Mappers.getMapper(EventoMapper.class));
    }

    @AfterEach
    void limpiarArchivos() throws Exception {
        for (Path archivo : _archivosCreados) {
            Files.deleteIfExists(archivo);
        }
    }

    private EventoModel evento(int id, EventoModel.EstadoEvento estado) {
        EventoModel evento = new EventoModel();
        evento.setId_evento(id);
        evento.setNombre("Torneo");
        evento.setVideojuego("Valorant");
        evento.setCategoria("Torneo");
        evento.setModalidad("Online");
        evento.setEstado(estado);
        return evento;
    }

    // ===== EVENTOS =====

    @Test
    void createAsignaEstadoActivoYUsuarioCreador() {
        EventoRequestDTO.Create request = EventoRequestDTO.Create.builder()
            .nombre("Torneo").videojuego("Valorant").categoria("Torneo").modalidad("Online").build();

        when(_repo.create(any())).thenReturn(1);
        when(_repo.getById(1)).thenReturn(Optional.of(evento(1, EventoModel.EstadoEvento.ACTIVO)));

        EventoResponseDTO response = _service.create(request, "organizador");

        assertEquals(1, response.getId_evento());

        ArgumentCaptor<EventoModel> captor = ArgumentCaptor.forClass(EventoModel.class);
        verify(_repo).create(captor.capture());
        assertEquals("organizador", captor.getValue().getUsuario_creador());
        assertEquals(EventoModel.EstadoEvento.ACTIVO, captor.getValue().getEstado());
    }

    @Test
    void createSinUsuarioOSinEventoCreadoLanzaError() {
        EventoRequestDTO.Create request = EventoRequestDTO.Create.builder().nombre("Torneo").build();

        assertThrows(RuntimeException.class, () -> _service.create(request, null));
        assertThrows(RuntimeException.class, () -> _service.create(request, " "));

        when(_repo.create(any())).thenReturn(5);
        when(_repo.getById(5)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> _service.create(request, "admin"));
    }

    @Test
    void obtenerEventosYObtenerPorId() {
        when(_repo.getAll()).thenReturn(List.of(evento(1, EventoModel.EstadoEvento.ACTIVO)));
        when(_repo.getById(1)).thenReturn(Optional.of(evento(1, EventoModel.EstadoEvento.ACTIVO)));
        when(_repo.getById(2)).thenReturn(Optional.empty());

        assertEquals(1, _service.obtenerEventos().size());
        assertEquals("Torneo", _service.obtenerEventoId(1).getNombre());
        assertThrows(RuntimeException.class, () -> _service.obtenerEventoId(2));
    }

    @Test
    void actualizarEventoCorrectoYErrores() {
        EventoRequestDTO.Update request = EventoRequestDTO.Update.builder()
            .id_evento(1).nombre("Nuevo nombre").videojuego("LoL").categoria("Torneo").modalidad("Online").build();

        when(_repo.getById(1)).thenReturn(Optional.of(evento(1, EventoModel.EstadoEvento.ACTIVO)));
        when(_repo.update(any())).thenReturn(1);
        assertEquals("Nuevo nombre", _service.actualizarEvento(request).getNombre());

        when(_repo.update(any())).thenReturn(0);
        assertThrows(RuntimeException.class, () -> _service.actualizarEvento(request));

        when(_repo.getById(1)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> _service.actualizarEvento(request));
    }

    @Test
    void desactivarEventoCorrectoYErrores() {
        when(_repo.getById(1)).thenReturn(Optional.of(evento(1, EventoModel.EstadoEvento.ACTIVO)));
        when(_repo.desactivate(1)).thenReturn(1);
        _service.desactivarEvento(1);
        verify(_repo).desactivate(1);

        when(_repo.getById(2)).thenReturn(Optional.of(evento(2, EventoModel.EstadoEvento.INACTIVO)));
        assertThrows(RuntimeException.class, () -> _service.desactivarEvento(2));

        when(_repo.getById(3)).thenReturn(Optional.of(evento(3, EventoModel.EstadoEvento.ACTIVO)));
        when(_repo.desactivate(3)).thenReturn(0);
        assertThrows(RuntimeException.class, () -> _service.desactivarEvento(3));

        when(_repo.getById(4)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> _service.desactivarEvento(4));
    }

    // ===== MULTIMEDIA =====

    @Test
    void agregarImagenValidaLaGuardaComoImagen() {
        when(_repo.getById(1)).thenReturn(Optional.of(evento(1, EventoModel.EstadoEvento.ACTIVO)));
        when(_repo.createMultimedia(any())).thenReturn(7);

        EventoMultimediaModel guardado = new EventoMultimediaModel();
        guardado.setId_multimedia(7);
        guardado.setTipo("IMAGEN");
        when(_repo.getMultimediaById(7)).thenReturn(Optional.of(guardado));

        MultipartFile archivo = new MockMultipartFile("archivo", "foto.PNG", "image/png", new byte[] {1, 2, 3});

        EventoMultimediaResponseDTO response = _service.agregarMultimedia(1, archivo);

        assertEquals("IMAGEN", response.getTipo());

        ArgumentCaptor<EventoMultimediaModel> captor = ArgumentCaptor.forClass(EventoMultimediaModel.class);
        verify(_repo).createMultimedia(captor.capture());

        // Se guarda con nombre aleatorio (UUID), no con el nombre original del usuario
        String ruta = captor.getValue().getRuta();
        assertTrue(ruta.startsWith("/img/eventos/"));
        assertFalse(ruta.contains("foto"));

        Path archivoGuardado = Path.of("src/main/resources/static" + ruta);
        _archivosCreados.add(archivoGuardado);
        assertTrue(Files.exists(archivoGuardado));
    }

    @Test
    void agregarVideoValidoLoGuardaComoVideo() {
        when(_repo.getById(1)).thenReturn(Optional.of(evento(1, EventoModel.EstadoEvento.ACTIVO)));
        when(_repo.createMultimedia(any())).thenReturn(8);
        when(_repo.getMultimediaById(8)).thenReturn(Optional.of(new EventoMultimediaModel()));

        MultipartFile archivo = new MockMultipartFile("archivo", "clip.mp4", "video/mp4", new byte[] {1});

        _service.agregarMultimedia(1, archivo);

        ArgumentCaptor<EventoMultimediaModel> captor = ArgumentCaptor.forClass(EventoMultimediaModel.class);
        verify(_repo).createMultimedia(captor.capture());
        assertEquals("VIDEO", captor.getValue().getTipo());

        _archivosCreados.add(Path.of("src/main/resources/static" + captor.getValue().getRuta()));
    }

    @Test
    void agregarMultimediaRechazaArchivosInvalidos() {
        when(_repo.getById(1)).thenReturn(Optional.of(evento(1, EventoModel.EstadoEvento.ACTIVO)));

        // Sin archivo o vacio
        assertThrows(RuntimeException.class, () -> _service.agregarMultimedia(1, null));
        assertThrows(RuntimeException.class, () -> _service.agregarMultimedia(1,
            new MockMultipartFile("archivo", "foto.jpg", "image/jpeg", new byte[0])));

        // Sin extension o nombre nulo
        assertThrows(RuntimeException.class, () -> _service.agregarMultimedia(1,
            new MockMultipartFile("archivo", "foto", "image/jpeg", new byte[] {1})));
        assertThrows(RuntimeException.class, () -> _service.agregarMultimedia(1,
            new MockMultipartFile("archivo", null, "image/jpeg", new byte[] {1})));

        // Extension no permitida (ej: script)
        assertThrows(RuntimeException.class, () -> _service.agregarMultimedia(1,
            new MockMultipartFile("archivo", "virus.exe", "application/octet-stream", new byte[] {1})));

        // Extension de imagen pero contenido declarado distinto
        assertThrows(RuntimeException.class, () -> _service.agregarMultimedia(1,
            new MockMultipartFile("archivo", "foto.jpg", "text/html", new byte[] {1})));
        assertThrows(RuntimeException.class, () -> _service.agregarMultimedia(1,
            new MockMultipartFile("archivo", "clip.mp4", "image/png", new byte[] {1})));
        assertThrows(RuntimeException.class, () -> _service.agregarMultimedia(1,
            new MockMultipartFile("archivo", "foto.jpg", null, new byte[] {1})));

        verify(_repo, never()).createMultimedia(any());
    }

    @Test
    void agregarMultimediaRechazaArchivoMayorA100MB() {
        when(_repo.getById(1)).thenReturn(Optional.of(evento(1, EventoModel.EstadoEvento.ACTIVO)));

        MultipartFile archivo = new MockMultipartFile("archivo", "grande.mp4", "video/mp4", new byte[] {1}) {
            @Override
            public long getSize() {
                return 101L * 1024 * 1024;
            }
        };

        assertThrows(RuntimeException.class, () -> _service.agregarMultimedia(1, archivo));
    }

    @Test
    void agregarMultimediaEliminaArchivoSiFallaLaBD() {
        when(_repo.getById(1)).thenReturn(Optional.of(evento(1, EventoModel.EstadoEvento.ACTIVO)));
        when(_repo.createMultimedia(any())).thenReturn(9);
        when(_repo.getMultimediaById(9)).thenReturn(Optional.empty());

        MultipartFile archivo = new MockMultipartFile("archivo", "foto.jpg", "image/jpeg", new byte[] {1});

        assertThrows(RuntimeException.class, () -> _service.agregarMultimedia(1, archivo));

        ArgumentCaptor<EventoMultimediaModel> captor = ArgumentCaptor.forClass(EventoMultimediaModel.class);
        verify(_repo).createMultimedia(captor.capture());
        assertFalse(Files.exists(Path.of("src/main/resources/static" + captor.getValue().getRuta())));
    }

    @Test
    void agregarMultimediaEventoInexistente() {
        when(_repo.getById(1)).thenReturn(Optional.empty());

        MultipartFile archivo = new MockMultipartFile("archivo", "foto.jpg", "image/jpeg", new byte[] {1});

        assertThrows(RuntimeException.class, () -> _service.agregarMultimedia(1, archivo));
    }

    @Test
    void obtenerMultimedia() {
        when(_repo.getById(1)).thenReturn(Optional.of(evento(1, EventoModel.EstadoEvento.ACTIVO)));
        when(_repo.getMultimediaByEvento(1)).thenReturn(List.of(new EventoMultimediaModel()));
        when(_repo.getById(2)).thenReturn(Optional.empty());

        assertEquals(1, _service.obtenerMultimedia(1).size());
        assertThrows(RuntimeException.class, () -> _service.obtenerMultimedia(2));
    }

    // ===== COMENTARIOS Y PUNTUACIONES =====

    @Test
    void agregarComentarioLimpiaEspaciosYGuarda() {
        when(_repo.getById(1)).thenReturn(Optional.of(evento(1, EventoModel.EstadoEvento.ACTIVO)));
        when(_repo.getComentarioEventoByUsuario(1, "gamer")).thenReturn(Optional.empty());
        when(_repo.createComentarioEvento(any())).thenReturn(3);
        when(_repo.getComentarioEventoById(3)).thenReturn(Optional.of(new ComentarioEventoModel()));

        ComentarioEventoRequestDTO request = new ComentarioEventoRequestDTO("  Muy bueno  ", 5);

        _service.agregarComentarioEvento(1, request, "gamer");

        ArgumentCaptor<ComentarioEventoModel> captor = ArgumentCaptor.forClass(ComentarioEventoModel.class);
        verify(_repo).createComentarioEvento(captor.capture());
        assertEquals("Muy bueno", captor.getValue().getContenido());
        assertEquals("gamer", captor.getValue().getUsername());
    }

    @Test
    void agregarSoloPuntuacionConComentarioEnBlanco() {
        when(_repo.getById(1)).thenReturn(Optional.of(evento(1, EventoModel.EstadoEvento.ACTIVO)));
        when(_repo.getComentarioEventoByUsuario(1, "gamer")).thenReturn(Optional.empty());
        when(_repo.createComentarioEvento(any())).thenReturn(3);
        when(_repo.getComentarioEventoById(3)).thenReturn(Optional.of(new ComentarioEventoModel()));

        _service.agregarComentarioEvento(1, new ComentarioEventoRequestDTO("   ", 4), "gamer");

        ArgumentCaptor<ComentarioEventoModel> captor = ArgumentCaptor.forClass(ComentarioEventoModel.class);
        verify(_repo).createComentarioEvento(captor.capture());
        assertNull(captor.getValue().getContenido());
    }

    @Test
    void unUsuarioNoPuedeComentarOPuntuarDosVecesElMismoEvento() {
        when(_repo.getById(1)).thenReturn(Optional.of(evento(1, EventoModel.EstadoEvento.ACTIVO)));
        when(_repo.getComentarioEventoByUsuario(1, "gamer")).thenReturn(Optional.of(new ComentarioEventoModel()));

        assertThrows(RuntimeException.class,
            () -> _service.agregarComentarioEvento(1, new ComentarioEventoRequestDTO("otra vez", 1), "gamer"));

        verify(_repo, never()).createComentarioEvento(any());
    }

    @Test
    void agregarComentarioErrores() {
        when(_repo.getById(2)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class,
            () -> _service.agregarComentarioEvento(2, new ComentarioEventoRequestDTO("hola", 3), "gamer"));

        when(_repo.getById(1)).thenReturn(Optional.of(evento(1, EventoModel.EstadoEvento.ACTIVO)));
        assertThrows(RuntimeException.class,
            () -> _service.agregarComentarioEvento(1, new ComentarioEventoRequestDTO("hola", 3), null));
        assertThrows(RuntimeException.class,
            () -> _service.agregarComentarioEvento(1, new ComentarioEventoRequestDTO("hola", 3), " "));
        assertThrows(RuntimeException.class,
            () -> _service.agregarComentarioEvento(1, new ComentarioEventoRequestDTO(null, null), "gamer"));

        when(_repo.getComentarioEventoByUsuario(1, "gamer")).thenReturn(Optional.empty());
        when(_repo.createComentarioEvento(any())).thenReturn(3);
        when(_repo.getComentarioEventoById(3)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class,
            () -> _service.agregarComentarioEvento(1, new ComentarioEventoRequestDTO("hola", null), "gamer"));
    }

    @Test
    void obtenerComentariosEvento() {
        when(_repo.getById(1)).thenReturn(Optional.of(evento(1, EventoModel.EstadoEvento.ACTIVO)));
        when(_repo.getComentariosEvento(1)).thenReturn(List.of(new ComentarioEventoModel()));
        when(_repo.getById(2)).thenReturn(Optional.empty());

        assertEquals(1, _service.obtenerComentariosEvento(1).size());
        assertThrows(RuntimeException.class, () -> _service.obtenerComentariosEvento(2));
    }

    // ===== MODERACION =====

    @Test
    void obtenerComentariosModeracionRetornaTodos() {
        when(_repo.getAllComentarios()).thenReturn(List.of(new ComentarioEventoModel(), new ComentarioEventoModel()));

        assertEquals(2, _service.obtenerComentariosModeracion().size());
    }

    @Test
    void moderarComentarioCambiaEstado() {
        ComentarioEventoModel comentario = new ComentarioEventoModel();
        comentario.setId_comentario(3);
        comentario.setEstado(ComentarioEventoModel.EstadoComentario.VISIBLE);

        when(_repo.getComentarioEventoById(3)).thenReturn(Optional.of(comentario));
        when(_repo.updateEstadoComentario(3, ComentarioEventoModel.EstadoComentario.OCULTO)).thenReturn(1);

        ComentarioEventoResponseDTO response = _service.moderarComentario(3, ComentarioEventoModel.EstadoComentario.OCULTO);

        assertEquals(ComentarioEventoModel.EstadoComentario.OCULTO, response.getEstado());
    }

    @Test
    void moderarComentarioErrores() {
        assertThrows(RuntimeException.class, () -> _service.moderarComentario(3, null));

        when(_repo.getComentarioEventoById(4)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class,
            () -> _service.moderarComentario(4, ComentarioEventoModel.EstadoComentario.OCULTO));

        when(_repo.getComentarioEventoById(5)).thenReturn(Optional.of(new ComentarioEventoModel()));
        when(_repo.updateEstadoComentario(5, ComentarioEventoModel.EstadoComentario.OCULTO)).thenReturn(0);
        assertThrows(RuntimeException.class,
            () -> _service.moderarComentario(5, ComentarioEventoModel.EstadoComentario.OCULTO));
    }

    @Test
    void obtenerEventosDestacadosConvierteLosDelRepositorio() {
        EventoModel evento = new EventoModel();
        evento.setId_evento(9);
        evento.setNombre("Destacado");

        when(_repo.getDestacados()).thenReturn(List.of(evento));

        List<EventoResponseDTO> destacados = _service.obtenerEventosDestacados();

        assertEquals(1, destacados.size());
        assertEquals("Destacado", destacados.get(0).getNombre());
    }
}
