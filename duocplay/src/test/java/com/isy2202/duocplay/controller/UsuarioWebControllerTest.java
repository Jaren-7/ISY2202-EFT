package com.isy2202.duocplay.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;

import com.isy2202.duocplay.dto.request.UsuarioRequestDTO;
import com.isy2202.duocplay.dto.response.UsuarioResponseDTO;
import com.isy2202.duocplay.service.interfaces.IUsuarioService;

@ExtendWith(MockitoExtension.class)
class UsuarioWebControllerTest {

    @Mock
    private IUsuarioService _service;

    @InjectMocks
    private UsuarioWebController _controller;

    private UsuarioRequestDTO.Create registro() {
        return new UsuarioRequestDTO.Create("Gamer", "gamer", "gamer@duocplay.cl", "Clave123", "USUARIO");
    }

    private UsuarioResponseDTO usuario() {
        UsuarioResponseDTO usuario = new UsuarioResponseDTO();
        usuario.setUsername("gamer");
        usuario.setNombre("Gamer");
        usuario.setEmail("gamer@duocplay.cl");
        usuario.setJuegos_interes("Valorant");
        usuario.setNotificar_eventos(true);
        return usuario;
    }

    // ===== REGISTRO =====

    @Test
    void formularioDeRegistro() {
        Model model = new ExtendedModelMap();

        assertEquals("registro", _controller.registro(model));
        assertTrue(model.getAttribute("usuario") instanceof UsuarioRequestDTO.Create);
    }

    @Test
    void registroValidoRedirigeAlLogin() {
        UsuarioRequestDTO.Create request = registro();
        BindingResult result = new BeanPropertyBindingResult(request, "usuario");

        assertEquals("redirect:/login?registrado", _controller.registrarUsuario(request, result, new ExtendedModelMap()));
        verify(_service).crearUsuario(request);
    }

    @Test
    void registroConErroresVuelveAlFormularioSinCrearUsuario() {
        UsuarioRequestDTO.Create request = registro();
        BindingResult result = new BeanPropertyBindingResult(request, "usuario");
        result.rejectValue("password", "Size", "La contraseña debe tener entre 8 y 72 caracteres");

        assertEquals("registro", _controller.registrarUsuario(request, result, new ExtendedModelMap()));
        verify(_service, never()).crearUsuario(any());
    }

    @Test
    void registroConUsuarioExistenteMuestraMensajeGenerico() {
        UsuarioRequestDTO.Create request = registro();
        when(_service.crearUsuario(request)).thenThrow(new RuntimeException("El Usuario ya existe"));

        Model model = new ExtendedModelMap();

        assertEquals("registro", _controller.registrarUsuario(request, new BeanPropertyBindingResult(request, "usuario"), model));
        assertTrue(model.getAttribute("error").toString().startsWith("No se pudo completar el registro"));
    }

    // ===== PERFIL =====

    @Test
    void perfilCargaLosDatosDelUsuarioAutenticado() {
        when(_service.obtenerPerfil("gamer")).thenReturn(usuario());

        Model model = new ExtendedModelMap();

        assertEquals("perfil", _controller.perfil(model, () -> "gamer"));

        UsuarioRequestDTO.Perfil perfil = (UsuarioRequestDTO.Perfil) model.getAttribute("perfil");
        assertEquals("Valorant", perfil.getJuegos_interes());
        assertTrue(perfil.isNotificar_eventos());
    }

    @Test
    void actualizarPerfilValidoRedirige() {
        UsuarioRequestDTO.Perfil request = new UsuarioRequestDTO.Perfil("Gamer", "gamer@duocplay.cl", "LoL", false, true);
        MockMultipartFile avatar = new MockMultipartFile("archivo_avatar", "a.png", "image/png", new byte[] {1});

        String vista = _controller.actualizarPerfil(request, new BeanPropertyBindingResult(request, "perfil"), avatar, new ExtendedModelMap(), () -> "gamer");

        assertEquals("redirect:/perfil?actualizado", vista);
        verify(_service).actualizarPerfil("gamer", request, avatar);
    }

    @Test
    void actualizarPerfilConErroresOAvatarInvalidoVuelveAlFormulario() {
        when(_service.obtenerPerfil("gamer")).thenReturn(usuario());

        UsuarioRequestDTO.Perfil request = new UsuarioRequestDTO.Perfil("", "gamer@duocplay.cl", null, false, false);
        BindingResult conErrores = new BeanPropertyBindingResult(request, "perfil");
        conErrores.rejectValue("nombre", "NotBlank", "El nombre no puede estar vacío");

        assertEquals("perfil", _controller.actualizarPerfil(request, conErrores, null, new ExtendedModelMap(), () -> "gamer"));

        UsuarioRequestDTO.Perfil valido = new UsuarioRequestDTO.Perfil("Gamer", "gamer@duocplay.cl", null, false, false);
        when(_service.actualizarPerfil("gamer", valido, null)).thenThrow(new RuntimeException("El avatar debe ser una imagen JPG, PNG o WEBP"));

        Model model = new ExtendedModelMap();
        assertEquals("perfil", _controller.actualizarPerfil(valido, new BeanPropertyBindingResult(valido, "perfil"), null, model, () -> "gamer"));
        assertEquals("El avatar debe ser una imagen JPG, PNG o WEBP", model.getAttribute("error"));
    }
}
