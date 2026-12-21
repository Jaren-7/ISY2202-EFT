package com.isy2202.duocplay.dto.request;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.isy2202.duocplay.model.PublicidadModel;

import jakarta.validation.Validation;
import jakarta.validation.Validator;

class PublicidadRequestDTOTest {

    private final Validator _validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void publicidadValidaMarcaYSeccionObligatorias() {
        PublicidadRequestDTO valida = new PublicidadRequestDTO("Marca", "Desc", "https://marca.cl", PublicidadModel.SeccionPublicidad.INICIO, null);

        assertTrue(_validator.validate(valida).isEmpty());
        assertEquals(2, _validator.validate(new PublicidadRequestDTO()).size());
    }

    @Test
    void urlConJavascriptUOtroProtocoloEsRechazada() {
        PublicidadRequestDTO javascript = new PublicidadRequestDTO("Marca", null, "javascript:alert(1)", PublicidadModel.SeccionPublicidad.INICIO, null);
        PublicidadRequestDTO ftp = new PublicidadRequestDTO("Marca", null, "ftp://marca.cl", PublicidadModel.SeccionPublicidad.EVENTOS, 1);

        assertEquals(1, _validator.validate(javascript).size());
        assertEquals(1, _validator.validate(ftp).size());
    }

    @Test
    void refreshTokenEsObligatorio() {
        assertEquals(1, _validator.validate(new RefreshTokenRequestDTO()).size());
        assertTrue(_validator.validate(new RefreshTokenRequestDTO("token")).isEmpty());
    }
}
