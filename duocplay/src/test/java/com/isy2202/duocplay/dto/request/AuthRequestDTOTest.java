package com.isy2202.duocplay.dto.request;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import jakarta.validation.Validation;
import jakarta.validation.Validator;

class AuthRequestDTOTest {

    private final Validator _validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void usuarioYPasswordSonObligatorios() {
        assertTrue(_validator.validate(new AuthRequestDTO("admin", "Clave123")).isEmpty());
        assertEquals(2, _validator.validate(new AuthRequestDTO("", " ")).size());
    }
}
