package com.isy2202.duocplay.repository.interfaces;

import java.util.List;
import java.util.Optional;

import com.isy2202.duocplay.model.PublicidadModel;

public interface IPublicidadRepository {

    int create(PublicidadModel publicidad);
    Optional<PublicidadModel> getById(int id_publicidad);
    List<PublicidadModel> getByEmpresa(String username_empresa);
    List<PublicidadModel> getActivasBySeccion(PublicidadModel.SeccionPublicidad seccion);
    List<PublicidadModel> getActivasByEvento(int id_evento);
    int updateEstado(int id_publicidad, PublicidadModel.EstadoPublicidad estado);
}
