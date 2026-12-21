package com.isy2202.duocplay.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.isy2202.duocplay.dto.request.PublicidadRequestDTO;
import com.isy2202.duocplay.dto.response.PublicidadResponseDTO;
import com.isy2202.duocplay.mapper.PublicidadMapper;
import com.isy2202.duocplay.model.EventoModel;
import com.isy2202.duocplay.model.PublicidadModel;
import com.isy2202.duocplay.repository.interfaces.IEventoRepository;
import com.isy2202.duocplay.repository.interfaces.IPublicidadRepository;
import com.isy2202.duocplay.service.interfaces.IPublicidadService;

@Service
public class PublicidadService implements IPublicidadService {

    private final IPublicidadRepository _repo;
    private final IEventoRepository _eventoRepo;
    private final PublicidadMapper _mapper;

    public PublicidadService(IPublicidadRepository repo, IEventoRepository eventoRepo, PublicidadMapper mapper) {
        _repo = repo;
        _eventoRepo = eventoRepo;
        _mapper = mapper;
    }

    @Override
    public PublicidadResponseDTO crearPublicidad(PublicidadRequestDTO request, String username_empresa) {

        if (username_empresa == null || username_empresa.isBlank()) {
            throw new RuntimeException("No se pudo identificar a la empresa");
        }

        // Si la marca estara presente en un evento, este debe existir y estar activo
        if (request.getId_evento() != null) {
            EventoModel evento = _eventoRepo.getById(request.getId_evento())
                .orElseThrow(() -> new RuntimeException("El evento no existe"));

            if (evento.getEstado() != EventoModel.EstadoEvento.ACTIVO) {
                throw new RuntimeException("El evento no está disponible");
            }
        }

        PublicidadModel publicidad = _mapper.toEntity(request);

        publicidad.setMarca(request.getMarca().trim());
        publicidad.setDescripcion(vacioANull(request.getDescripcion()));
        publicidad.setUrl_sitio(vacioANull(request.getUrl_sitio()));
        publicidad.setUsername_empresa(username_empresa);
        publicidad.setEstado(PublicidadModel.EstadoPublicidad.ACTIVA);

        int id_publicidad = _repo.create(publicidad);

        PublicidadModel creada = _repo.getById(id_publicidad)
            .orElseThrow(() -> new RuntimeException("No se pudo recuperar la publicidad creada"));

        return _mapper.toResponse(creada);
    }

    @Override
    public List<PublicidadResponseDTO> obtenerPublicidadEmpresa(String username_empresa) {
        return _mapper.toResponseList(_repo.getByEmpresa(username_empresa));
    }

    @Override
    public List<PublicidadResponseDTO> obtenerPublicidadSeccion(PublicidadModel.SeccionPublicidad seccion) {
        return _mapper.toResponseList(_repo.getActivasBySeccion(seccion));
    }

    @Override
    public List<PublicidadResponseDTO> obtenerMarcasEvento(int id_evento) {
        return _mapper.toResponseList(_repo.getActivasByEvento(id_evento));
    }

    @Override
    public void desactivarPublicidad(int id_publicidad, String username_empresa) {

        PublicidadModel publicidad = _repo.getById(id_publicidad)
            .orElseThrow(() -> new RuntimeException("La publicidad no existe"));

        // Una empresa solo puede gestionar su propia publicidad
        if (!publicidad.getUsername_empresa().equals(username_empresa)) {
            throw new RuntimeException("No tiene permiso para modificar esta publicidad");
        }

        if (publicidad.getEstado() == PublicidadModel.EstadoPublicidad.INACTIVA) {
            throw new RuntimeException("La publicidad ya se encuentra inactiva");
        }

        int filasActualizadas = _repo.updateEstado(id_publicidad, PublicidadModel.EstadoPublicidad.INACTIVA);

        if (filasActualizadas == 0) {
            throw new RuntimeException("No se pudo desactivar la publicidad");
        }
    }

    private String vacioANull(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
