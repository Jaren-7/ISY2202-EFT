package com.isy2202.duocplay.dto.response;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import com.isy2202.duocplay.model.EventoModel;

class EventoResponseDTOTest {

    @Test
    void settersYGetters() {
        EventoResponseDTO dto = new EventoResponseDTO();
        dto.setNombre("Torneo");
        dto.setEstado(EventoModel.EstadoEvento.ACTIVO);

        assertEquals("Torneo", dto.getNombre());
        assertEquals(EventoModel.EstadoEvento.ACTIVO, dto.getEstado());
    }
}
