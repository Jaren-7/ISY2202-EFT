package com.isy2202.duocplay.dto.response;

import java.time.LocalDateTime;

import com.isy2202.duocplay.model.ComentarioEventoModel;

import lombok.Data;

@Data 
public class ComentarioEventoResponseDTO {
    
    private int id_comentario;
    private int id_evento;
    private String username;
    private String contenido;
    private Integer puntuacion;
    private LocalDateTime fecha_creacion;
    private ComentarioEventoModel.EstadoComentario estado;
}
