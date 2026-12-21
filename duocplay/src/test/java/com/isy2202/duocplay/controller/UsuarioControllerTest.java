package com.isy2202.duocplay.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import com.isy2202.duocplay.dto.request.UsuarioRequestDTO;
import com.isy2202.duocplay.dto.response.UsuarioResponseDTO;
import com.isy2202.duocplay.service.interfaces.IUsuarioService;

@ExtendWith(MockitoExtension.class)
class UsuarioControllerTest {

    @Mock
    private IUsuarioService _service;

    @InjectMocks
    private UsuarioController _controller;

    @Test
    void crearUsuarioRetorna201() {
        UsuarioRequestDTO.Create request = UsuarioRequestDTO.Create.builder().username("gamer").build();
        when(_service.crearUsuario(request)).thenReturn(5);

        var response = _controller.CrearUsuario(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(5, response.getBody());
    }

    @Test
    void obtenerYBuscarUsuarios() {
        UsuarioResponseDTO usuario = UsuarioResponseDTO.builder().username("gamer").build();
        when(_service.getAll()).thenReturn(List.of(usuario));
        when(_service.buscarUsuarioId(1)).thenReturn(usuario);

        assertEquals(1, _controller.ObtenerUsuarios().getBody().size());
        assertEquals("gamer", _controller.BuscarUsuarioId(1).getBody().getUsername());
    }

    @Test
    void actualizarYDesactivarUsuario() {
        UsuarioRequestDTO.Update request = UsuarioRequestDTO.Update.builder().id_usuario(1).nombre("Nuevo").build();
        when(_service.actualizarUsuario(request)).thenReturn(UsuarioResponseDTO.builder().nombre("Nuevo").build());

        assertEquals("Nuevo", _controller.ActualizarUsuario(request).getBody().getNombre());

        assertEquals(HttpStatus.NO_CONTENT, _controller.DesactivarUsuario(1).getStatusCode());
        verify(_service).desactivarUsuario(1);
    }
}
