package com.isy2202.duocplay.service.interfaces;

import java.util.List;

import com.isy2202.duocplay.dto.request.PublicidadRequestDTO;
import com.isy2202.duocplay.dto.response.PublicidadResponseDTO;
import com.isy2202.duocplay.model.PublicidadModel;

public interface IPublicidadService {

    PublicidadResponseDTO crearPublicidad(PublicidadRequestDTO request, String username_empresa);
    List<PublicidadResponseDTO> obtenerPublicidadEmpresa(String username_empresa);
    List<PublicidadResponseDTO> obtenerPublicidadSeccion(PublicidadModel.SeccionPublicidad seccion);
    List<PublicidadResponseDTO> obtenerMarcasEvento(int id_evento);
    void desactivarPublicidad(int id_publicidad, String username_empresa);
}
