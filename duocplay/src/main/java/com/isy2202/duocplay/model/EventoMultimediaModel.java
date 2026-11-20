package com.isy2202.duocplay.model;

import java.time.LocalDateTime;

import lombok.Data;

@Data 
public class EventoMultimediaModel {
    private int id_multimedia;
    private int id_evento;
    private String tipo;
    private String ruta;
    private LocalDateTime fecha_creacion;

}
