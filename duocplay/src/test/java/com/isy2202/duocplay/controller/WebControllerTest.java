package com.isy2202.duocplay.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.web.server.ResponseStatusException;

import com.isy2202.duocplay.dto.request.ComentarioEventoRequestDTO;
import com.isy2202.duocplay.dto.request.EventoRequestDTO;
import com.isy2202.duocplay.dto.response.ComentarioEventoResponseDTO;
import com.isy2202.duocplay.dto.response.EventoResponseDTO;
import com.isy2202.duocplay.dto.response.PublicidadResponseDTO;
import com.isy2202.duocplay.model.ComentarioEventoModel;
import com.isy2202.duocplay.model.EventoModel;
import com.isy2202.duocplay.model.PublicidadModel;
import com.isy2202.duocplay.service.interfaces.IEventoService;
import com.isy2202.duocplay.service.interfaces.IPublicidadService;

@ExtendWith(MockitoExtension.class)
class WebControllerTest {

    @Mock
    private IEventoService _service;

    @Mock
    private IPublicidadService _publicidadService;

    @InjectMocks
    private WebController _controller;

    private EventoResponseDTO evento(int id, String nombre, String videojuego, EventoModel.EstadoEvento estado, LocalDateTime inicio) {
        EventoResponseDTO evento = new EventoResponseDTO();
        evento.setId_evento(id);
        evento.setNombre(nombre);
        evento.setVideojuego(videojuego);
        evento.setCategoria("Torneo");
        evento.setModalidad("Online");
        evento.setUbicacion(null);
        evento.setEstado(estado);
        evento.setFecha_inicio(inicio);
        return evento;
    }

    private EventoRequestDTO.Create eventoValido() {
        return EventoRequestDTO.Create.builder()
            .nombre("Copa Valorant")
            .videojuego("Valorant")
            .categoria("Torneo")
            .modalidad("Presencial")
            .fecha_inicio(LocalDateTime.now().plusDays(5))
            .build();
    }

    @SuppressWarnings("unchecked")
    private List<EventoResponseDTO> lista(Model model, String atributo) {
        return (List<EventoResponseDTO>) model.getAttribute(atributo);
    }

    // ===== PAGINA DE INICIO =====

    @Test
    void inicioMuestraProximosEventosActivosOrdenadosPorFecha() {
        LocalDateTime ahora = LocalDateTime.now();

        when(_service.obtenerEventos()).thenReturn(List.of(
            evento(1, "Pasado", "LoL", EventoModel.EstadoEvento.ACTIVO, ahora.minusDays(10)),
            evento(2, "Inactivo", "LoL", EventoModel.EstadoEvento.INACTIVO, ahora.plusDays(1)),
            evento(3, "Lejano", "LoL", EventoModel.EstadoEvento.ACTIVO, ahora.plusDays(30)),
            evento(4, "Cercano", "LoL", EventoModel.EstadoEvento.ACTIVO, ahora.plusDays(2)),
            evento(5, "SinFecha", "LoL", EventoModel.EstadoEvento.ACTIVO, null)
        ));
        when(_service.obtenerEventosDestacados()).thenReturn(List.of());

        Model model = new ExtendedModelMap();
        String vista = _controller.inicio(model);

        assertEquals("index", vista);

        List<EventoResponseDTO> proximos = lista(model, "proximosEventos");
        assertEquals(2, proximos.size());
        assertEquals("Cercano", proximos.get(0).getNombre());
        assertEquals("Lejano", proximos.get(1).getNombre());
    }

    @Test
    void inicioMuestraMaximo3DestacadosYPublicidadDeInicio() {
        when(_service.obtenerEventos()).thenReturn(List.of());
        when(_service.obtenerEventosDestacados()).thenReturn(List.of(
            evento(1, "A", "LoL", EventoModel.EstadoEvento.ACTIVO, null),
            evento(2, "B", "LoL", EventoModel.EstadoEvento.ACTIVO, null),
            evento(3, "C", "LoL", EventoModel.EstadoEvento.ACTIVO, null),
            evento(4, "D", "LoL", EventoModel.EstadoEvento.ACTIVO, null)
        ));
        when(_publicidadService.obtenerPublicidadSeccion(PublicidadModel.SeccionPublicidad.INICIO))
            .thenReturn(List.of(new PublicidadResponseDTO()));

        Model model = new ExtendedModelMap();
        _controller.inicio(model);

        assertEquals(3, lista(model, "eventosDestacados").size());
        assertEquals(1, ((List<?>) model.getAttribute("publicidad")).size());
    }

    // ===== LISTADO Y FILTROS =====

    @Test
    void eventosSinFiltrosMuestraSoloActivosYPublicidadDeEventos() {
        when(_service.obtenerEventos()).thenReturn(List.of(
            evento(1, "Torneo LoL", "League of Legends", EventoModel.EstadoEvento.ACTIVO, LocalDateTime.now()),
            evento(2, "Cerrado", "Valorant", EventoModel.EstadoEvento.INACTIVO, LocalDateTime.now())
        ));

        Model model = new ExtendedModelMap();
        String vista = _controller.eventos(null, " ", null, null, null, null, model);

        assertEquals("eventos", vista);
        assertEquals(1, lista(model, "eventos").size());
        verify(_publicidadService).obtenerPublicidadSeccion(PublicidadModel.SeccionPublicidad.EVENTOS);
    }

    @Test
    void filtrosIgnoranMayusculasYEspacios() {
        when(_service.obtenerEventos()).thenReturn(List.of(
            evento(1, "Torneo LoL", "League of Legends", EventoModel.EstadoEvento.ACTIVO, LocalDateTime.now()),
            evento(2, "Copa Valorant", "Valorant", EventoModel.EstadoEvento.ACTIVO, LocalDateTime.now())
        ));

        Model model = new ExtendedModelMap();
        _controller.eventos("  TORNEO ", "league", "torneo", "ONLINE", null, null, model);

        List<EventoResponseDTO> eventos = lista(model, "eventos");
        assertEquals(1, eventos.size());
        assertEquals("Torneo LoL", eventos.get(0).getNombre());
        assertEquals("  TORNEO ", model.getAttribute("nombre"));
    }

    @Test
    void filtroPorUbicacionExcluyeEventosSinUbicacion() {
        when(_service.obtenerEventos()).thenReturn(List.of(
            evento(1, "Torneo", "LoL", EventoModel.EstadoEvento.ACTIVO, LocalDateTime.now())
        ));

        Model model = new ExtendedModelMap();
        _controller.eventos(null, null, null, null, "Santiago", null, model);

        assertEquals(0, lista(model, "eventos").size());
    }

    @Test
    void filtroPorFechaIncluyeEventosQueSeRealizanEseDia() {
        EventoResponseDTO deUnDia = evento(1, "Un dia", "LoL", EventoModel.EstadoEvento.ACTIVO, LocalDateTime.of(2026, 12, 20, 18, 0));

        EventoResponseDTO deVariosDias = evento(2, "Varios dias", "LoL", EventoModel.EstadoEvento.ACTIVO, LocalDateTime.of(2026, 12, 18, 10, 0));
        deVariosDias.setFecha_fin(LocalDateTime.of(2026, 12, 21, 20, 0));

        EventoResponseDTO otroDia = evento(3, "Otro dia", "LoL", EventoModel.EstadoEvento.ACTIVO, LocalDateTime.of(2026, 12, 25, 10, 0));
        EventoResponseDTO sinFecha = evento(4, "Sin fecha", "LoL", EventoModel.EstadoEvento.ACTIVO, null);

        when(_service.obtenerEventos()).thenReturn(List.of(deUnDia, deVariosDias, otroDia, sinFecha));

        Model model = new ExtendedModelMap();
        _controller.eventos(null, null, null, null, null, LocalDate.of(2026, 12, 20), model);

        List<EventoResponseDTO> eventos = lista(model, "eventos");
        assertEquals(2, eventos.size());
        assertTrue(eventos.contains(deUnDia));
        assertTrue(eventos.contains(deVariosDias));
        assertEquals(LocalDate.of(2026, 12, 20), model.getAttribute("fecha"));
    }

    // ===== DETALLE =====

    @Test
    void detalleEventoActivoCargaMultimediaComentariosYMarcas() {
        when(_service.obtenerEventoId(1)).thenReturn(evento(1, "Torneo", "LoL", EventoModel.EstadoEvento.ACTIVO, null));
        when(_service.obtenerMultimedia(1)).thenReturn(List.of());
        when(_service.obtenerComentariosEvento(1)).thenReturn(List.of(new ComentarioEventoResponseDTO()));
        when(_publicidadService.obtenerMarcasEvento(1)).thenReturn(List.of(new PublicidadResponseDTO()));

        Model model = new ExtendedModelMap();
        String vista = _controller.detalleEvento(1, model);

        assertEquals("detalle-evento", vista);
        assertEquals(1, ((List<?>) model.getAttribute("comentarios")).size());
        assertEquals(1, ((List<?>) model.getAttribute("marcas")).size());
    }

    @Test
    void detalleEventoInactivoRetorna404() {
        when(_service.obtenerEventoId(2)).thenReturn(evento(2, "Cerrado", "LoL", EventoModel.EstadoEvento.INACTIVO, null));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
            () -> _controller.detalleEvento(2, new ExtendedModelMap()));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    // ===== REGISTRO DE EVENTOS =====

    @Test
    void formularioDeNuevoEvento() {
        Model model = new ExtendedModelMap();

        assertEquals("evento-form", _controller.nuevoEvento(model));
        assertTrue(model.getAttribute("evento") instanceof EventoRequestDTO.Create);
    }

    @Test
    void crearEventoValidoRedirigeAlDetalle() {
        EventoRequestDTO.Create request = eventoValido();
        EventoResponseDTO creado = evento(7, "Copa Valorant", "Valorant", EventoModel.EstadoEvento.ACTIVO, request.getFecha_inicio());

        when(_service.create(request, "gamer")).thenReturn(creado);

        BindingResult result = new BeanPropertyBindingResult(request, "evento");

        assertEquals("redirect:/eventos/7", _controller.crearEvento(request, result, new ExtendedModelMap(), () -> "gamer"));
    }

    @Test
    void crearEventoSinFechaOConFechaFinAnteriorVuelveAlFormulario() {
        EventoRequestDTO.Create sinFecha = eventoValido();
        sinFecha.setFecha_inicio(null);

        BindingResult resultSinFecha = new BeanPropertyBindingResult(sinFecha, "evento");
        assertEquals("evento-form", _controller.crearEvento(sinFecha, resultSinFecha, new ExtendedModelMap(), () -> "gamer"));
        assertTrue(resultSinFecha.hasFieldErrors("fecha_inicio"));

        EventoRequestDTO.Create finAnterior = eventoValido();
        finAnterior.setFecha_fin(finAnterior.getFecha_inicio().minusHours(2));

        BindingResult resultFin = new BeanPropertyBindingResult(finAnterior, "evento");
        assertEquals("evento-form", _controller.crearEvento(finAnterior, resultFin, new ExtendedModelMap(), () -> "gamer"));
        assertTrue(resultFin.hasFieldErrors("fecha_fin"));

        verify(_service, never()).create(any(), any());
    }

    @Test
    void crearEventoConFechaFinValidaYErrorDelServicioMuestraMensaje() {
        EventoRequestDTO.Create request = eventoValido();
        request.setFecha_fin(request.getFecha_inicio().plusHours(3));

        when(_service.create(request, "gamer")).thenThrow(new RuntimeException("error de BD"));

        Model model = new ExtendedModelMap();
        BindingResult result = new BeanPropertyBindingResult(request, "evento");

        assertEquals("evento-form", _controller.crearEvento(request, result, model, () -> "gamer"));
        assertEquals("No se pudo registrar el evento", model.getAttribute("error"));
    }

    // ===== FORMULARIOS =====

    @Test
    void subirMultimediaRedirigeAlDetalle() {
        MockMultipartFile archivo = new MockMultipartFile("archivo", "foto.jpg", "image/jpeg", new byte[] {1});

        assertEquals("redirect:/eventos/1", _controller.agregarMultimedia(1, archivo));
        verify(_service).agregarMultimedia(1, archivo);
    }

    @Test
    void comentarConSesionRedirigeYSinSesionRetorna401() {
        ComentarioEventoRequestDTO request = new ComentarioEventoRequestDTO("Bueno", 4);

        assertEquals("redirect:/eventos/1", _controller.agregarComentario(1, request, () -> "gamer"));
        verify(_service).agregarComentarioEvento(1, request, "gamer");

        assertThrows(ResponseStatusException.class, () -> _controller.agregarComentario(1, request, null));
    }

    @Test
    void comentarioSinSesionNoLlegaAlServicio() {
        ComentarioEventoRequestDTO request = new ComentarioEventoRequestDTO("Bueno", 4);

        assertThrows(ResponseStatusException.class, () -> _controller.agregarComentario(1, request, null));
        verify(_service, never()).agregarComentarioEvento(any(Integer.class), any(), any());
    }

    // ===== MODERACION Y LOGIN =====

    @Test
    void paginaDeModeracionListaComentarios() {
        when(_service.obtenerComentariosModeracion()).thenReturn(List.of(new ComentarioEventoResponseDTO()));

        Model model = new ExtendedModelMap();

        assertEquals("moderacion-comentarios", _controller.moderacionComentarios(model));
        assertEquals(1, ((List<?>) model.getAttribute("comentarios")).size());
    }

    @Test
    void ocultarYPublicarComentarioRedirigen() {
        assertEquals("redirect:/admin/comentarios", _controller.ocultarComentario(5));
        verify(_service).moderarComentario(5, ComentarioEventoModel.EstadoComentario.OCULTO);

        assertEquals("redirect:/admin/comentarios", _controller.publicarComentario(5));
        verify(_service).moderarComentario(5, ComentarioEventoModel.EstadoComentario.VISIBLE);
    }

    @Test
    void paginaDeLogin() {
        assertEquals("login", _controller.login());
    }
}
