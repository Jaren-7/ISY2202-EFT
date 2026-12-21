package com.isy2202.duocplay.dto.request;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import jakarta.validation.Validation;
import jakarta.validation.Validator;

class UsuarioRequestDTOTest {

    private final Validator _validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void createValidaEmailYCamposObligatorios() {
        UsuarioRequestDTO.Create valido = new UsuarioRequestDTO.Create("Gamer", "gamer", "gamer@duocplay.cl", "Clave123", "USUARIO");
        UsuarioRequestDTO.Create emailMalo = new UsuarioRequestDTO.Create("Gamer", "gamer", "correo-malo", "Clave123", null);

        assertNotNull(new UsuarioRequestDTO());
        assertTrue(_validator.validate(valido).isEmpty());
        assertEquals(1, _validator.validate(emailMalo).size());
        assertEquals(4, _validator.validate(new UsuarioRequestDTO.Create()).size());
    }

    @Test
    void updateValidaNombreYEmail() {
        assertEquals(2, _validator.validate(new UsuarioRequestDTO.Update(1, "", "")).size());
    }

    @Test
    void createRechazaClaveCortaUsernameInvalidoYRolAdministrativo() {
        assertEquals(1, _validator.validate(new UsuarioRequestDTO.Create("Gamer", "gamer", "gamer@duocplay.cl", "corta", null)).size());
        assertEquals(1, _validator.validate(new UsuarioRequestDTO.Create("Gamer", "ga mer<>", "gamer@duocplay.cl", "Clave123", null)).size());
        assertEquals(1, _validator.validate(new UsuarioRequestDTO.Create("Gamer", "gamer", "gamer@duocplay.cl", "Clave123", "ADMIN")).size());
        assertTrue(_validator.validate(new UsuarioRequestDTO.Create("Marca", "marca_gamer", "marca@duocplay.cl", "Clave123", "EMPRESA")).isEmpty());
    }

    @Test
    void perfilValidaDatosObligatoriosYLargoDeJuegos() {
        UsuarioRequestDTO.Perfil valido = new UsuarioRequestDTO.Perfil("Gamer", "gamer@duocplay.cl", "Valorant", true, false);
        UsuarioRequestDTO.Perfil juegosLargo = new UsuarioRequestDTO.Perfil("Gamer", "gamer@duocplay.cl", "x".repeat(301), false, false);

        assertTrue(_validator.validate(valido).isEmpty());
        assertEquals(1, _validator.validate(juegosLargo).size());
        assertEquals(2, _validator.validate(new UsuarioRequestDTO.Perfil()).size());
    }
}
