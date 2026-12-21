package com.isy2202.duocplay.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import com.isy2202.duocplay.dto.request.PublicidadRequestDTO;
import com.isy2202.duocplay.dto.response.EventoResponseDTO;
import com.isy2202.duocplay.model.EventoModel;
import com.isy2202.duocplay.model.PublicidadModel;
import com.isy2202.duocplay.service.interfaces.IEventoService;
import com.isy2202.duocplay.service.interfaces.IPublicidadService;

@ExtendWith(MockitoExtension.class)
class PublicidadWebControllerTest {

    @Mock
    private IPublicidadService _service;

    @Mock
    private IEventoService _eventoService;

    @InjectMocks
    private PublicidadWebController _controller;

    private EventoResponseDTO evento(int id, EventoModel.EstadoEvento estado) {
        EventoResponseDTO evento = new EventoResponseDTO();
        evento.setId_evento(id);
        evento.setEstado(estado);
        return evento;
    }

    private PublicidadRequestDTO request() {
        return new PublicidadRequestDTO("Marca", null, null, PublicidadModel.SeccionPublicidad.INICIO, null);
    }

    @Test
    void paginaMuestraPublicidadDeLaEmpresaYSoloEventosActivos() {
        when(_eventoService.obtenerEventos()).thenReturn(List.of(
            evento(1, EventoModel.EstadoEvento.ACTIVO),
            evento(2, EventoModel.EstadoEvento.INACTIVO)
        ));
        when(_service.obtenerPublicidadEmpresa("empresa")).thenReturn(List.of());

        Model model = new ExtendedModelMap();

        assertEquals("empresa-publicidad", _controller.publicidad(model, () -> "empresa"));
        assertEquals(1, ((List<?>) model.getAttribute("eventosActivos")).size());
    }

    @Test
    void crearPublicidadValidaRedirigeConMensaje() {
        PublicidadRequestDTO request = request();
        RedirectAttributesModelMap redirect = new RedirectAttributesModelMap();

        String vista = _controller.crearPublicidad(request, new BeanPropertyBindingResult(request, "publicidad"), new ExtendedModelMap(), () -> "empresa", redirect);

        assertEquals("redirect:/empresa/publicidad", vista);
        assertEquals("Publicidad registrada correctamente", redirect.getFlashAttributes().get("mensaje"));
        verify(_service).crearPublicidad(request, "empresa");
    }

    @Test
    void crearPublicidadConErroresOFallaDelServicioVuelveALaPagina() {
        PublicidadRequestDTO request = request();
        BindingResult conErrores = new BeanPropertyBindingResult(request, "publicidad");
        conErrores.rejectValue("marca", "NotBlank", "Debe ingresar la marca");

        assertEquals("empresa-publicidad", _controller.crearPublicidad(request, conErrores, new ExtendedModelMap(), () -> "empresa", new RedirectAttributesModelMap()));
        verify(_service, never()).crearPublicidad(any(), any());

        when(_service.crearPublicidad(request, "empresa")).thenThrow(new RuntimeException("El evento no existe"));

        Model model = new ExtendedModelMap();
        assertEquals("empresa-publicidad", _controller.crearPublicidad(request, new BeanPropertyBindingResult(request, "publicidad"), model, () -> "empresa", new RedirectAttributesModelMap()));
        assertEquals("El evento no existe", model.getAttribute("error"));
    }

    @Test
    void desactivarPublicidadInformaResultado() {
        RedirectAttributesModelMap ok = new RedirectAttributesModelMap();
        assertEquals("redirect:/empresa/publicidad", _controller.desactivarPublicidad(1, () -> "empresa", ok));
        assertEquals("Publicidad desactivada", ok.getFlashAttributes().get("mensaje"));

        doThrow(new RuntimeException("No tiene permiso para modificar esta publicidad"))
            .when(_service).desactivarPublicidad(2, "empresa");

        RedirectAttributesModelMap error = new RedirectAttributesModelMap();
        assertEquals("redirect:/empresa/publicidad", _controller.desactivarPublicidad(2, () -> "empresa", error));
        assertEquals("No tiene permiso para modificar esta publicidad", error.getFlashAttributes().get("error"));
    }
}
