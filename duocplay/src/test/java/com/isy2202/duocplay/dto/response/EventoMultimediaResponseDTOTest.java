package com.isy2202.duocplay.dto.response;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class EventoMultimediaResponseDTOTest {

    @Test
    void builderAsignaLosDatos() {
        EventoMultimediaResponseDTO dto = EventoMultimediaResponseDTO.builder().tipo("IMAGEN").ruta("/img/x.jpg").build();

        assertEquals("IMAGEN", dto.getTipo());
        assertEquals(dto, EventoMultimediaResponseDTO.builder().tipo("IMAGEN").ruta("/img/x.jpg").build());
    }
}
