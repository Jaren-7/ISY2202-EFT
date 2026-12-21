package com.isy2202.duocplay.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

class ApiExceptionHandlerTest {

    private final ApiExceptionHandler _handler = new ApiExceptionHandler();

    @Test
    void reglaDeNegocioRetorna400ConMensaje() {
        ResponseEntity<Map<String, String>> respuesta =
            _handler.manejarReglaDeNegocio(new RuntimeException("Ya has comentado o puntuado este evento"));

        assertEquals(HttpStatus.BAD_REQUEST, respuesta.getStatusCode());
        assertEquals("Ya has comentado o puntuado este evento", respuesta.getBody().get("error"));
    }

    @Test
    void otrosErroresNoExponenDetalles() {
        IllegalStateException error = new IllegalStateException("detalle interno de la base de datos");

        IllegalStateException lanzada = assertThrows(IllegalStateException.class, () -> _handler.manejarReglaDeNegocio(error));

        assertSame(error, lanzada);
    }

}
