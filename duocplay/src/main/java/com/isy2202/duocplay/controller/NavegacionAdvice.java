package com.isy2202.duocplay.controller;

import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

// DATOS DE LA BARRA DE NAVEGACION, COMUNES A TODAS LAS PAGINAS THYMELEAF
@ControllerAdvice(assignableTypes = {
    WebController.class,
    UsuarioWebController.class,
    PublicidadWebController.class
})
public class NavegacionAdvice {

    @ModelAttribute
    public void datosNavegacion(Model model, Authentication authentication) {

        boolean autenticado = authentication != null && authentication.isAuthenticated();

        model.addAttribute("usuarioAutenticado", autenticado);
        model.addAttribute("esAdmin", autenticado && tieneRol(authentication, "ROLE_ADMIN"));
        model.addAttribute("esEmpresa", autenticado && tieneRol(authentication, "ROLE_EMPRESA"));
        model.addAttribute("usuarioActual", autenticado ? authentication.getName() : null);
    }

    private boolean tieneRol(Authentication authentication, String rol) {
        return authentication.getAuthorities().stream()
            .anyMatch(autoridad -> rol.equals(autoridad.getAuthority()));
    }
}
