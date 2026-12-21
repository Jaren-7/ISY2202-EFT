package com.isy2202.duocplay.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.isy2202.duocplay.dto.response.ComentarioEventoResponseDTO;
import com.isy2202.duocplay.model.ComentarioEventoModel.EstadoComentario;
import com.isy2202.duocplay.service.interfaces.IEventoService;

@ExtendWith(MockitoExtension.class)
class ModeracionControllerTest {

    @Mock
    private IEventoService _service;

    @InjectMocks
    private ModeracionController _controller;

    private ComentarioEventoResponseDTO comentario(EstadoComentario estado) {
        ComentarioEventoResponseDTO dto = new ComentarioEventoResponseDTO();
        dto.setEstado(estado);
        return dto;
    }

    @Test
    void obtenerComentariosParaModerar() {
        when(_service.obtenerComentariosModeracion()).thenReturn(List.of(comentario(EstadoComentario.VISIBLE)));

        assertEquals(1, _controller.ObtenerComentarios().getBody().size());
    }

    @Test
    void ocultarYPublicarComentario() {
        when(_service.moderarComentario(1, EstadoComentario.OCULTO)).thenReturn(comentario(EstadoComentario.OCULTO));
        when(_service.moderarComentario(1, EstadoComentario.VISIBLE)).thenReturn(comentario(EstadoComentario.VISIBLE));

        assertEquals(EstadoComentario.OCULTO, _controller.OcultarComentario(1).getBody().getEstado());
        assertEquals(EstadoComentario.VISIBLE, _controller.PublicarComentario(1).getBody().getEstado());
    }
}
