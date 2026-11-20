package com.isy2202.duocplay.dto.response;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@NoArgsConstructor 
@AllArgsConstructor 
@Builder 
public class EventoMultimediaResponseDTO {
    private int id_multimedia;
    private int id_evento;
    private String tipo;
    private String ruta;
    private LocalDateTime fecha_creacion;
}
