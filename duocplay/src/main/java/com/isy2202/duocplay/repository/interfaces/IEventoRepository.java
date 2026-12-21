package com.isy2202.duocplay.repository.interfaces;

import java.util.List;
import java.util.Optional;

import com.isy2202.duocplay.model.ComentarioEventoModel;
import com.isy2202.duocplay.model.EventoModel;
import com.isy2202.duocplay.model.EventoMultimediaModel;

public interface IEventoRepository {
    
    List<EventoModel> getAll();
    List<EventoModel> getDestacados();

    Optional<EventoModel> getById(int id_evento);

    int create(EventoModel evento);

    int update(EventoModel evento);

    int desactivate(int id_evento);

    int createMultimedia(EventoMultimediaModel multimedia);

    Optional<EventoMultimediaModel> getMultimediaById(int id_multimedia);

    List<EventoMultimediaModel> getMultimediaByEvento(int id_evento);

    int createComentarioEvento(ComentarioEventoModel comentario);

    Optional<ComentarioEventoModel> getComentarioEventoById(int id_comentario);

    Optional<ComentarioEventoModel> getComentarioEventoByUsuario(int id_evento, String username);

    List<ComentarioEventoModel> getComentariosEvento(int id_evento);

    List<ComentarioEventoModel> getAllComentarios();

    int updateEstadoComentario(int id_comentario, ComentarioEventoModel.EstadoComentario estado);
}
