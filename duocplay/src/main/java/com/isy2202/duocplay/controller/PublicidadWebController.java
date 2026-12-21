package com.isy2202.duocplay.controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.isy2202.duocplay.dto.request.PublicidadRequestDTO;
import com.isy2202.duocplay.model.EventoModel;
import com.isy2202.duocplay.service.interfaces.IEventoService;
import com.isy2202.duocplay.service.interfaces.IPublicidadService;

import jakarta.validation.Valid;

// GESTION DE MARCAS Y PUBLICIDAD (SOLO USUARIOS EMPRESA)
@Controller
@RequestMapping("/empresa/publicidad")
public class PublicidadWebController {

    private static final String VISTA_PUBLICIDAD = "empresa-publicidad";
    private static final String REDIRECT_PUBLICIDAD = "redirect:/empresa/publicidad";

    private final IPublicidadService _service;
    private final IEventoService _eventoService;

    public PublicidadWebController(IPublicidadService service, IEventoService eventoService) {
        _service = service;
        _eventoService = eventoService;
    }

    @GetMapping
    public String publicidad(Model model, Principal principal) {
        model.addAttribute("publicidad", new PublicidadRequestDTO());
        cargarDatos(model, principal);
        return VISTA_PUBLICIDAD;
    }

    @PostMapping
    public String crearPublicidad(@Valid @ModelAttribute("publicidad") PublicidadRequestDTO request, BindingResult result, Model model, Principal principal, RedirectAttributes redirect) {

        if (result.hasErrors()) {
            cargarDatos(model, principal);
            return VISTA_PUBLICIDAD;
        }

        try {
            _service.crearPublicidad(request, principal.getName());
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            cargarDatos(model, principal);
            return VISTA_PUBLICIDAD;
        }

        redirect.addFlashAttribute("mensaje", "Publicidad registrada correctamente");
        return REDIRECT_PUBLICIDAD;
    }

    @PostMapping("/{id_publicidad}/desactivar")
    public String desactivarPublicidad(@PathVariable int id_publicidad, Principal principal, RedirectAttributes redirect) {

        try {
            _service.desactivarPublicidad(id_publicidad, principal.getName());
            redirect.addFlashAttribute("mensaje", "Publicidad desactivada");
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }

        return REDIRECT_PUBLICIDAD;
    }

    // Publicidad de la empresa y eventos activos para elegir donde estara presente
    private void cargarDatos(Model model, Principal principal) {

        model.addAttribute("misPublicidades", _service.obtenerPublicidadEmpresa(principal.getName()));

        model.addAttribute("eventosActivos", _eventoService.obtenerEventos().stream()
            .filter(evento -> evento.getEstado() == EventoModel.EstadoEvento.ACTIVO)
            .toList());
    }
}
