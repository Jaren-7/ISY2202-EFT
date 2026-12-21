package com.isy2202.duocplay.model;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class PublicidadModel {

    // SECCIONES DEL SITIO DONDE SE PUEDE MOSTRAR LA PUBLICIDAD
    public enum SeccionPublicidad {
        INICIO,
        EVENTOS
    }

    public enum EstadoPublicidad {
        ACTIVA,
        INACTIVA
    }

    private int id_publicidad;
    private String username_empresa;
    private String marca;
    private String descripcion;
    private String url_sitio;
    private SeccionPublicidad seccion;
    private Integer id_evento;
    private EstadoPublicidad estado;
    private LocalDateTime fecha_creacion;
}
