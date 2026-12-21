package com.isy2202.duocplay.service.interfaces;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.isy2202.duocplay.dto.request.EventoRequestDTO;
import com.isy2202.duocplay.dto.response.ComentarioEventoResponseDTO;
import com.isy2202.duocplay.dto.request.ComentarioEventoRequestDTO;
import com.isy2202.duocplay.dto.response.EventoMultimediaResponseDTO;
import com.isy2202.duocplay.dto.response.EventoResponseDTO;
import com.isy2202.duocplay.model.ComentarioEventoModel;

public interface IEventoService {
    
    EventoResponseDTO create(EventoRequestDTO.Create request,String usuario_creador);

    List<EventoResponseDTO> obtenerEventos();
    List<EventoResponseDTO> obtenerEventosDestacados();

    EventoResponseDTO obtenerEventoId(int id_evento);

    EventoResponseDTO actualizarEvento(EventoRequestDTO.Update request);

    void desactivarEvento(int id_evento);
    
    EventoMultimediaResponseDTO agregarMultimedia(int id_evento, MultipartFile archivo);

    List<EventoMultimediaResponseDTO> obtenerMultimedia(int id_evento);

    ComentarioEventoResponseDTO agregarComentarioEvento(int id_evento, ComentarioEventoRequestDTO request, String username);

    List<ComentarioEventoResponseDTO> obtenerComentariosEvento(int id_evento);

    List<ComentarioEventoResponseDTO> obtenerComentariosModeracion();

    ComentarioEventoResponseDTO moderarComentario(int id_comentario, ComentarioEventoModel.EstadoComentario estado);

}
