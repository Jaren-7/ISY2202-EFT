package com.isy2202.duocplay.model;

import java.time.LocalDateTime;

import lombok.Data;

@Data 
public class ComentarioEventoModel {

    // ESTADOS PARA LA MODERACION DE COMENTARIOS
    public enum EstadoComentario {
        VISIBLE,
        OCULTO
    }

    private int id_comentario;
    private int id_evento;
    private String username;
    private String contenido;
    private Integer puntuacion;
    private LocalDateTime fecha_creacion;
    private EstadoComentario estado;
}
