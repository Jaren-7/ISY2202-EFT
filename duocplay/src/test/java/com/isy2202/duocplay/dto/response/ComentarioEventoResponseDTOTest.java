package com.isy2202.duocplay.dto.response;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import com.isy2202.duocplay.model.ComentarioEventoModel;

class ComentarioEventoResponseDTOTest {

    @Test
    void settersYGetters() {
        ComentarioEventoResponseDTO dto = new ComentarioEventoResponseDTO();
        dto.setUsername("gamer");
        dto.setPuntuacion(4);
        dto.setEstado(ComentarioEventoModel.EstadoComentario.VISIBLE);

        assertEquals("gamer", dto.getUsername());
        assertEquals(4, dto.getPuntuacion());
        assertEquals(ComentarioEventoModel.EstadoComentario.VISIBLE, dto.getEstado());
    }
}
