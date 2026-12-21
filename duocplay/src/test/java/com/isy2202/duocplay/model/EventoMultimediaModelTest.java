package com.isy2202.duocplay.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class EventoMultimediaModelTest {

    @Test
    void settersYGetters() {
        EventoMultimediaModel multimedia = new EventoMultimediaModel();
        multimedia.setTipo("IMAGEN");
        multimedia.setRuta("/img/eventos/foto.jpg");

        assertEquals("IMAGEN", multimedia.getTipo());
        assertEquals("/img/eventos/foto.jpg", multimedia.getRuta());
    }
}
