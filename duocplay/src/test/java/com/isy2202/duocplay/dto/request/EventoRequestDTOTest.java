package com.isy2202.duocplay.dto.request;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import jakarta.validation.Validation;
import jakarta.validation.Validator;

class EventoRequestDTOTest {

    private final Validator _validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void createValidaCamposObligatorios() {
        EventoRequestDTO.Create valido = EventoRequestDTO.Create.builder()
            .nombre("Torneo").videojuego("LoL").categoria("Torneo").modalidad("Online").build();

        assertNotNull(new EventoRequestDTO());
        assertTrue(_validator.validate(valido).isEmpty());
        assertFalse(_validator.validate(new EventoRequestDTO.Create()).isEmpty());
    }

    @Test
    void updateRequiereFechaInicioYNombreMaximo150() {
        EventoRequestDTO.Update update = EventoRequestDTO.Update.builder()
            .id_evento(1).nombre("x".repeat(151)).videojuego("LoL").categoria("Torneo").modalidad("Online").build();

        assertFalse(_validator.validate(update).isEmpty());
    }
}
