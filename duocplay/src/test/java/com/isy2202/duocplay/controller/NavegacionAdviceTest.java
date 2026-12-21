package com.isy2202.duocplay.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;

class NavegacionAdviceTest {

    private final NavegacionAdvice _advice = new NavegacionAdvice();

    private Authentication usuarioConRol(String username, String rol) {
        return new UsernamePasswordAuthenticationToken(username, null, List.of(new SimpleGrantedAuthority(rol)));
    }

    @Test
    void visitanteNoAutenticado() {
        Model model = new ExtendedModelMap();
        _advice.datosNavegacion(model, null);

        assertEquals(false, model.getAttribute("usuarioAutenticado"));
        assertEquals(false, model.getAttribute("esAdmin"));
        assertEquals(false, model.getAttribute("esEmpresa"));
        assertNull(model.getAttribute("usuarioActual"));
    }

    @Test
    void identificaAdministradorYEmpresa() {
        Model admin = new ExtendedModelMap();
        _advice.datosNavegacion(admin, usuarioConRol("admin", "ROLE_ADMIN"));

        assertEquals(true, admin.getAttribute("usuarioAutenticado"));
        assertEquals(true, admin.getAttribute("esAdmin"));
        assertEquals(false, admin.getAttribute("esEmpresa"));
        assertEquals("admin", admin.getAttribute("usuarioActual"));

        Model empresa = new ExtendedModelMap();
        _advice.datosNavegacion(empresa, usuarioConRol("marca", "ROLE_EMPRESA"));

        assertEquals(false, empresa.getAttribute("esAdmin"));
        assertEquals(true, empresa.getAttribute("esEmpresa"));
    }

    @Test
    void autenticacionNoValidadaSeTrataComoVisitante() {
        Model model = new ExtendedModelMap();

        // Token sin autoridades: isAuthenticated() es false
        _advice.datosNavegacion(model, new UsernamePasswordAuthenticationToken("gamer", null));

        assertEquals(false, model.getAttribute("usuarioAutenticado"));
        assertEquals(false, model.getAttribute("esAdmin"));
    }
}
