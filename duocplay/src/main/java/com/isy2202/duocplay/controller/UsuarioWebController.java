package com.isy2202.duocplay.controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.isy2202.duocplay.dto.request.UsuarioRequestDTO;
import com.isy2202.duocplay.dto.response.UsuarioResponseDTO;
import com.isy2202.duocplay.service.interfaces.IUsuarioService;

import jakarta.validation.Valid;

// PAGINAS DE REGISTRO Y PERFIL DE USUARIO
@Controller
public class UsuarioWebController {

    private static final String VISTA_REGISTRO = "registro";
    private static final String VISTA_PERFIL = "perfil";

    private final IUsuarioService _service;

    public UsuarioWebController(IUsuarioService service) {
        _service = service;
    }

    // REGISTRO DE USUARIOS (GAMER O EMPRESA)
    @GetMapping("/registro")
    public String registro(Model model) {
        model.addAttribute("usuario", new UsuarioRequestDTO.Create());
        return VISTA_REGISTRO;
    }

    @PostMapping("/registro")
    public String registrarUsuario(@Valid @ModelAttribute("usuario") UsuarioRequestDTO.Create request, BindingResult result, Model model) {

        if (result.hasErrors()) {
            return VISTA_REGISTRO;
        }

        try {
            _service.crearUsuario(request);
        } catch (RuntimeException e) {
            // Mensaje generico para no revelar informacion interna
            model.addAttribute("error", "No se pudo completar el registro. El nombre de usuario puede estar en uso.");
            return VISTA_REGISTRO;
        }

        return "redirect:/login?registrado";
    }

    // PERFIL DEL USUARIO AUTENTICADO
    @GetMapping("/perfil")
    public String perfil(Model model, Principal principal) {

        UsuarioResponseDTO usuario = _service.obtenerPerfil(principal.getName());

        model.addAttribute("usuario", usuario);
        model.addAttribute("perfil", UsuarioRequestDTO.Perfil.builder()
            .nombre(usuario.getNombre())
            .email(usuario.getEmail())
            .juegos_interes(usuario.getJuegos_interes())
            .notificar_eventos(usuario.isNotificar_eventos())
            .notificar_promociones(usuario.isNotificar_promociones())
            .build());

        return VISTA_PERFIL;
    }

    @PostMapping("/perfil")
    public String actualizarPerfil(
            @Valid @ModelAttribute("perfil") UsuarioRequestDTO.Perfil request,
            BindingResult result,
            @RequestParam(value = "archivo_avatar", required = false) MultipartFile avatar,
            Model model,
            Principal principal) {

        if (result.hasErrors()) {
            model.addAttribute("usuario", _service.obtenerPerfil(principal.getName()));
            return VISTA_PERFIL;
        }

        try {
            _service.actualizarPerfil(principal.getName(), request, avatar);
        } catch (RuntimeException e) {
            model.addAttribute("usuario", _service.obtenerPerfil(principal.getName()));
            model.addAttribute("error", e.getMessage());
            return VISTA_PERFIL;
        }

        return "redirect:/perfil?actualizado";
    }
}
