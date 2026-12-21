package com.isy2202.duocplay.dto.request;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import jakarta.validation.Validation;
import jakarta.validation.Validator;

class ComentarioEventoRequestDTOTest {

    private final Validator _validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void puntuacionSoloEntre1Y5() {
        assertTrue(_validator.validate(new ComentarioEventoRequestDTO("Bueno", 1)).isEmpty());
        assertTrue(_validator.validate(new ComentarioEventoRequestDTO("Bueno", 5)).isEmpty());
        assertEquals(1, _validator.validate(new ComentarioEventoRequestDTO("Bueno", 0)).size());
        assertEquals(1, _validator.validate(new ComentarioEventoRequestDTO("Bueno", 6)).size());
    }

    @Test
    void comentarioNoSuperaLos1000Caracteres() {
        assertEquals(1, _validator.validate(new ComentarioEventoRequestDTO("a".repeat(1001), null)).size());
    }
}
