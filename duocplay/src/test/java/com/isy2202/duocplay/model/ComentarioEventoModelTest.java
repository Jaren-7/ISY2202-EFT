package com.isy2202.duocplay.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ComentarioEventoModelTest {

    @Test
    void estadosDeModeracion() {
        ComentarioEventoModel comentario = new ComentarioEventoModel();
        comentario.setEstado(ComentarioEventoModel.EstadoComentario.valueOf("OCULTO"));

        assertEquals(ComentarioEventoModel.EstadoComentario.OCULTO, comentario.getEstado());
        assertEquals(2, ComentarioEventoModel.EstadoComentario.values().length);
    }
}
