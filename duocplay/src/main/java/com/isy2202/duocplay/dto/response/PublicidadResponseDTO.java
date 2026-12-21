package com.isy2202.duocplay.dto.response;

import java.time.LocalDateTime;

import com.isy2202.duocplay.model.PublicidadModel;

import lombok.Data;

@Data
public class PublicidadResponseDTO {
    private int id_publicidad;
    private String username_empresa;
    private String marca;
    private String descripcion;
    private String url_sitio;
    private PublicidadModel.SeccionPublicidad seccion;
    private Integer id_evento;
    private PublicidadModel.EstadoPublicidad estado;
    private LocalDateTime fecha_creacion;
}
