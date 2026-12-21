package com.isy2202.duocplay.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class EventoModelTest {

    @Test
    void estadosDelEvento() {
        EventoModel evento = new EventoModel();
        evento.setEstado(EventoModel.EstadoEvento.valueOf("INACTIVO"));

        assertEquals(EventoModel.EstadoEvento.INACTIVO, evento.getEstado());
        assertEquals(2, EventoModel.EstadoEvento.values().length);
    }
}
