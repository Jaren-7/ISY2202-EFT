package com.isy2202.duocplay.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import com.isy2202.duocplay.dto.request.EventoRequestDTO;
import com.isy2202.duocplay.model.ComentarioEventoModel;
import com.isy2202.duocplay.model.EventoModel;
import com.isy2202.duocplay.model.EventoMultimediaModel;

class EventoMapperTest {

    private final EventoMapper _mapper = Mappers.getMapper(EventoMapper.class);

    @Test
    void toEntityCreateNoPermiteDefinirEstadoNiCreador() {
        EventoRequestDTO.Create request = EventoRequestDTO.Create.builder()
            .nombre("Torneo").videojuego("LoL").categoria("Torneo").modalidad("Online").build();

        EventoModel evento = _mapper.toEntityCreate(request);

        assertEquals("Torneo", evento.getNombre());
        assertNull(evento.getEstado());
        assertNull(evento.getUsuario_creador());
    }

    @Test
    void updateEntityMantieneIdYCreador() {
        EventoModel evento = new EventoModel();
        evento.setId_evento(1);
        evento.setUsuario_creador("organizador");

        _mapper.updateEntity(EventoRequestDTO.Update.builder().id_evento(99).nombre("Nuevo").build(), evento);

        assertEquals(1, evento.getId_evento());
        assertEquals("organizador", evento.getUsuario_creador());
        assertEquals("Nuevo", evento.getNombre());
    }

    @Test
    void convierteModelosAResponse() {
        EventoModel evento = new EventoModel();
        evento.setNombre("Torneo");
        EventoMultimediaModel multimedia = new EventoMultimediaModel();
        multimedia.setTipo("VIDEO");
        ComentarioEventoModel comentario = new ComentarioEventoModel();
        comentario.setContenido("Hola");

        assertEquals("Torneo", _mapper.toResponse(evento).getNombre());
        assertEquals(1, _mapper.toResponseList(List.of(evento)).size());
        assertEquals("VIDEO", _mapper.toMultimediaResponse(multimedia).getTipo());
        assertEquals("Hola", _mapper.toComentarioEventoResponse(comentario).getContenido());
    }
}
