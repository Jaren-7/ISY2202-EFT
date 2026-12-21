package com.isy2202.duocplay.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.isy2202.duocplay.dto.request.PublicidadRequestDTO;
import com.isy2202.duocplay.dto.response.PublicidadResponseDTO;
import com.isy2202.duocplay.mapper.PublicidadMapper;
import com.isy2202.duocplay.model.EventoModel;
import com.isy2202.duocplay.model.PublicidadModel;
import com.isy2202.duocplay.repository.interfaces.IEventoRepository;
import com.isy2202.duocplay.repository.interfaces.IPublicidadRepository;

@ExtendWith(MockitoExtension.class)
class PublicidadServiceTest {

    @Mock
    private IPublicidadRepository _repo;

    @Mock
    private IEventoRepository _eventoRepo;

    private PublicidadService _service;

    @BeforeEach
    void setUp() {
        _service = new PublicidadService(_repo, _eventoRepo, Mappers.getMapper(PublicidadMapper.class));
    }

    private PublicidadRequestDTO request(Integer id_evento) {
        return PublicidadRequestDTO.builder()
            .marca("  HyperGamer ")
            .descripcion(" ")
            .url_sitio(" https://hypergamer.cl ")
            .seccion(PublicidadModel.SeccionPublicidad.INICIO)
            .id_evento(id_evento)
            .build();
    }

    private PublicidadModel publicidad(String empresa, PublicidadModel.EstadoPublicidad estado) {
        PublicidadModel publicidad = new PublicidadModel();
        publicidad.setId_publicidad(1);
        publicidad.setUsername_empresa(empresa);
        publicidad.setMarca("HyperGamer");
        publicidad.setEstado(estado);
        return publicidad;
    }

    private EventoModel evento(EventoModel.EstadoEvento estado) {
        EventoModel evento = new EventoModel();
        evento.setId_evento(3);
        evento.setEstado(estado);
        return evento;
    }

    // ===== CREAR =====

    @Test
    void crearPublicidadGuardaDatosLimpiosYActiva() {
        when(_repo.create(any())).thenReturn(1);
        when(_repo.getById(1)).thenReturn(Optional.of(publicidad("empresa", PublicidadModel.EstadoPublicidad.ACTIVA)));

        PublicidadResponseDTO response = _service.crearPublicidad(request(null), "empresa");

        ArgumentCaptor<PublicidadModel> captor = ArgumentCaptor.forClass(PublicidadModel.class);
        verify(_repo).create(captor.capture());

        PublicidadModel guardada = captor.getValue();
        assertEquals("HyperGamer", guardada.getMarca());
        assertNull(guardada.getDescripcion());
        assertEquals("https://hypergamer.cl", guardada.getUrl_sitio());
        assertEquals("empresa", guardada.getUsername_empresa());
        assertEquals(PublicidadModel.EstadoPublicidad.ACTIVA, guardada.getEstado());
        assertEquals("HyperGamer", response.getMarca());
    }

    @Test
    void crearPublicidadEnEventoActivo() {
        when(_eventoRepo.getById(3)).thenReturn(Optional.of(evento(EventoModel.EstadoEvento.ACTIVO)));
        when(_repo.create(any())).thenReturn(1);
        when(_repo.getById(1)).thenReturn(Optional.of(publicidad("empresa", PublicidadModel.EstadoPublicidad.ACTIVA)));

        PublicidadRequestDTO request = request(3);
        request.setDescripcion("Teclados mecanicos");
        request.setUrl_sitio(null);

        _service.crearPublicidad(request, "empresa");

        ArgumentCaptor<PublicidadModel> captor = ArgumentCaptor.forClass(PublicidadModel.class);
        verify(_repo).create(captor.capture());
        assertEquals(3, captor.getValue().getId_evento());
        assertEquals("Teclados mecanicos", captor.getValue().getDescripcion());
        assertNull(captor.getValue().getUrl_sitio());
    }

    @Test
    void crearPublicidadFallaConEventoInexistenteOInactivoOSinEmpresa() {
        when(_eventoRepo.getById(3)).thenReturn(Optional.of(evento(EventoModel.EstadoEvento.INACTIVO)));
        when(_eventoRepo.getById(4)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> _service.crearPublicidad(request(3), "empresa"));
        assertThrows(RuntimeException.class, () -> _service.crearPublicidad(request(4), "empresa"));
        assertThrows(RuntimeException.class, () -> _service.crearPublicidad(request(null), null));
        assertThrows(RuntimeException.class, () -> _service.crearPublicidad(request(null), " "));

        verify(_repo, never()).create(any());
    }

    @Test
    void crearPublicidadFallaSiNoSePuedeRecuperar() {
        when(_repo.create(any())).thenReturn(1);
        when(_repo.getById(1)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> _service.crearPublicidad(request(null), "empresa"));
    }

    // ===== CONSULTAS =====

    @Test
    void consultasConviertenLaPublicidadDelRepositorio() {
        PublicidadModel activa = publicidad("empresa", PublicidadModel.EstadoPublicidad.ACTIVA);

        when(_repo.getByEmpresa("empresa")).thenReturn(List.of(activa));
        when(_repo.getActivasBySeccion(PublicidadModel.SeccionPublicidad.EVENTOS)).thenReturn(List.of(activa));
        when(_repo.getActivasByEvento(3)).thenReturn(List.of());

        assertEquals(1, _service.obtenerPublicidadEmpresa("empresa").size());
        assertEquals(1, _service.obtenerPublicidadSeccion(PublicidadModel.SeccionPublicidad.EVENTOS).size());
        assertEquals(0, _service.obtenerMarcasEvento(3).size());
    }

    // ===== DESACTIVAR =====

    @Test
    void desactivarPublicidadPropia() {
        when(_repo.getById(1)).thenReturn(Optional.of(publicidad("empresa", PublicidadModel.EstadoPublicidad.ACTIVA)));
        when(_repo.updateEstado(1, PublicidadModel.EstadoPublicidad.INACTIVA)).thenReturn(1);

        _service.desactivarPublicidad(1, "empresa");

        verify(_repo).updateEstado(1, PublicidadModel.EstadoPublicidad.INACTIVA);
    }

    @Test
    void empresaNoPuedeDesactivarPublicidadDeOtraEmpresa() {
        when(_repo.getById(1)).thenReturn(Optional.of(publicidad("otra_empresa", PublicidadModel.EstadoPublicidad.ACTIVA)));

        assertThrows(RuntimeException.class, () -> _service.desactivarPublicidad(1, "empresa"));
        verify(_repo, never()).updateEstado(any(Integer.class), any());
    }

    @Test
    void desactivarFallaSiNoExisteYaEstaInactivaONoSeActualiza() {
        when(_repo.getById(1)).thenReturn(Optional.empty());
        when(_repo.getById(2)).thenReturn(Optional.of(publicidad("empresa", PublicidadModel.EstadoPublicidad.INACTIVA)));

        PublicidadModel activa = publicidad("empresa", PublicidadModel.EstadoPublicidad.ACTIVA);
        activa.setId_publicidad(3);
        when(_repo.getById(3)).thenReturn(Optional.of(activa));
        when(_repo.updateEstado(3, PublicidadModel.EstadoPublicidad.INACTIVA)).thenReturn(0);

        assertThrows(RuntimeException.class, () -> _service.desactivarPublicidad(1, "empresa"));
        assertThrows(RuntimeException.class, () -> _service.desactivarPublicidad(2, "empresa"));
        assertThrows(RuntimeException.class, () -> _service.desactivarPublicidad(3, "empresa"));
    }
}
