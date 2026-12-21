package com.isy2202.duocplay.dto.response;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class UsuarioResponseDTOTest {

    @Test
    void builderAsignaLosDatos() {
        UsuarioResponseDTO dto = UsuarioResponseDTO.builder().username("gamer").rol("USUARIO").build();

        assertEquals("gamer", dto.getUsername());
        assertEquals(dto, UsuarioResponseDTO.builder().username("gamer").rol("USUARIO").build());
    }
}
