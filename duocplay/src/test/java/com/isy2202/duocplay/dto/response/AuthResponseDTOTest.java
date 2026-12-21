package com.isy2202.duocplay.dto.response;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class AuthResponseDTOTest {

    @Test
    void builderAsignaLosDatos() {
        AuthResponseDTO dto = AuthResponseDTO.builder().accessToken("t").tokenType("Bearer").username("admin").rol("ADMIN").build();

        assertEquals("ADMIN", dto.getRol());
        assertEquals(dto, AuthResponseDTO.builder().accessToken("t").tokenType("Bearer").username("admin").rol("ADMIN").build());
    }
}
