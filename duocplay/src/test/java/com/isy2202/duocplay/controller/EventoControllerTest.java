package com.isy2202.duocplay.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.security.Principal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.isy2202.duocplay.dto.request.ComentarioEventoRequestDTO;
import com.isy2202.duocplay.dto.request.EventoRequestDTO;
import com.isy2202.duocplay.dto.response.ComentarioEventoResponseDTO;
import com.isy2202.duocplay.dto.response.EventoMultimediaResponseDTO;
import com.isy2202.duocplay.dto.response.EventoResponseDTO;
import com.isy2202.duocplay.service.interfaces.IEventoService;

@ExtendWith(MockitoExtension.class)
class EventoControllerTest {

    @Mock
    private IEventoService _service;

    @InjectMocks
    private EventoController _controller;

    private final Principal _principal = () -> "organizador";

    @Test
    void crearEventoUsaElUsuarioAutenticado() {
        EventoRequestDTO.Create request = EventoRequestDTO.Create.builder().nombre("Torneo").build();
        when(_service.create(request, "organizador")).thenReturn(new EventoResponseDTO());

        assertEquals(HttpStatus.CREATED, _controller.CrearEvento(request, _principal).getStatusCode());
    }

    @Test
    void crearEventoSinSesionRetorna401() {
        EventoRequestDTO.Create request = EventoRequestDTO.Create.builder().build();

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
            () -> _controller.CrearEvento(request, null));

        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
        verify(_service, never()).create(any(), any());
    }

    @Test
    void obtenerActualizarYDesactivarEventos() {
        EventoResponseDTO evento = new EventoResponseDTO();
        evento.setNombre("Torneo");
        EventoRequestDTO.Update update = EventoRequestDTO.Update.builder().id_evento(1).build();

        when(_service.obtenerEventos()).thenReturn(List.of(evento));
        when(_service.obtenerEventoId(1)).thenReturn(evento);
        when(_service.actualizarEvento(update)).thenReturn(evento);

        assertEquals(1, _controller.ObtenerEventos().getBody().size());
        assertEquals("Torneo", _controller.ObtenerEventoId(1).getBody().getNombre());
        assertEquals("Torneo", _controller.ActualizarEvento(update).getBody().getNombre());
        assertEquals(HttpStatus.NO_CONTENT, _controller.DesactivarEvento(1).getStatusCode());
    }

    @Test
    void agregarYObtenerMultimedia() {
        MockMultipartFile archivo = new MockMultipartFile("archivo", "foto.jpg", "image/jpeg", new byte[] {1});
        when(_service.agregarMultimedia(1, archivo)).thenReturn(new EventoMultimediaResponseDTO());
        when(_service.obtenerMultimedia(1)).thenReturn(List.of(new EventoMultimediaResponseDTO()));

        assertEquals(HttpStatus.CREATED, _controller.AgregarMultimedia(1, archivo).getStatusCode());
        assertEquals(1, _controller.ObtenerMultimedia(1).getBody().size());
    }

    @Test
    void agregarComentarioConYSinSesion() {
        ComentarioEventoRequestDTO request = new ComentarioEventoRequestDTO("Buen evento", 5);
        when(_service.agregarComentarioEvento(1, request, "organizador")).thenReturn(new ComentarioEventoResponseDTO());

        assertEquals(HttpStatus.CREATED, _controller.AgregarComentario(1, request, _principal).getStatusCode());
        assertThrows(ResponseStatusException.class, () -> _controller.AgregarComentario(1, request, null));
    }

    @Test
    void obtenerComentarios() {
        when(_service.obtenerComentariosEvento(1)).thenReturn(List.of(new ComentarioEventoResponseDTO()));

        assertEquals(1, _controller.ObtenerComentarios(1).getBody().size());
    }
}
