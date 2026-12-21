package com.isy2202.duocplay.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.isy2202.duocplay.dto.request.PublicidadRequestDTO;
import com.isy2202.duocplay.dto.response.PublicidadResponseDTO;
import com.isy2202.duocplay.model.PublicidadModel;

@Mapper(componentModel = "spring")
public interface PublicidadMapper {

    @Mapping(target = "id_publicidad", ignore = true)
    @Mapping(target = "username_empresa", ignore = true)
    @Mapping(target = "estado", ignore = true)
    @Mapping(target = "fecha_creacion", ignore = true)
    PublicidadModel toEntity(PublicidadRequestDTO request);

    PublicidadResponseDTO toResponse(PublicidadModel publicidad);

    List<PublicidadResponseDTO> toResponseList(List<PublicidadModel> publicidades);
}
