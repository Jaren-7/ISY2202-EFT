package com.isy2202.duocplay.repository.impl;

import java.sql.Timestamp;
import java.sql.Types;
import java.util.List;
import java.util.Optional;

import org.jdbi.v3.core.Jdbi;
import org.jdbi.v3.core.statement.Update;
import org.springframework.stereotype.Repository;

import com.isy2202.duocplay.model.ComentarioEventoModel;
import com.isy2202.duocplay.model.EventoModel;
import com.isy2202.duocplay.model.EventoMultimediaModel;
import com.isy2202.duocplay.repository.interfaces.IEventoRepository;

@Repository 
public class EventoRepository  implements IEventoRepository {

    private final Jdbi _jdbi;

    public EventoRepository(Jdbi jdbi) {
        _jdbi = jdbi;
    }


    @Override
    public List<EventoModel> getAll() {
        String sql = """
        SELECT * FROM DUOCPLAY.EVENTO
        ORDER BY FECHA_INICIO DESC
        """;

        return _jdbi.withHandle(handle ->
            handle.createQuery(sql)
            .mapToBean(EventoModel.class)
            .list()
        );
    }

    // EVENTOS DESTACADOS: eventos activos con mejor puntuacion promedio
    @Override
    public List<EventoModel> getDestacados() {
        String sql = """
        SELECT E.*
        FROM DUOCPLAY.EVENTO E
        JOIN (
            SELECT ID_EVENTO, AVG(PUNTUACION) AS PROMEDIO
            FROM DUOCPLAY.COMENTARIO_EVENTO
            WHERE PUNTUACION IS NOT NULL
            AND ESTADO = :estado_comentario
            GROUP BY ID_EVENTO
        ) C ON C.ID_EVENTO = E.ID_EVENTO
        WHERE E.ESTADO = :estado_evento
        ORDER BY C.PROMEDIO DESC, E.FECHA_INICIO DESC
        """;

        return _jdbi.withHandle(handle ->
            handle.createQuery(sql)
            .bind("estado_comentario", ComentarioEventoModel.EstadoComentario.VISIBLE)
            .bind("estado_evento", EventoModel.EstadoEvento.ACTIVO)
            .mapToBean(EventoModel.class)
            .list()
        );
    }

    @Override
    public Optional<EventoModel> getById(int id_evento) {
        
        String sql = """
        SELECT * FROM DUOCPLAY.EVENTO
        WHERE ID_EVENTO = :id_evento 
        """;

        return _jdbi.withHandle(handle -> 
            handle.createQuery(sql)
            .bind("id_evento", id_evento)
            .mapToBean(EventoModel.class)
            .findOne()
        );
    }

    @Override
    public int create(EventoModel evento) {
        String sql = """
        INSERT INTO DUOCPLAY.EVENTO (
                    NOMBRE,
                    DESCRIPCION,
                    VIDEOJUEGO,
                    CATEGORIA,
                    MODALIDAD,
                    UBICACION,
                    URL_EVENTO,
                    FECHA_INICIO,
                    FECHA_FIN,
                    ESTADO,
                    USUARIO_CREADOR,
                    DIRECCION,
                    ORGANIZADORES,
                    EXPOSITORES,
                    ESTACIONAMIENTO,
                    LOCOMOCION,
                    COMIDA,
                    ALOJAMIENTO
                ) VALUES (
                    :nombre,
                    :descripcion,
                    :videojuego,
                    :categoria,
                    :modalidad,
                    :ubicacion,
                    :url_evento,
                    COALESCE(:fecha_inicio, SYSTIMESTAMP),
                    :fecha_fin,
                    :estado,
                    :usuario_creador,
                    :direccion,
                    :organizadores,
                    :expositores,
                    :estacionamiento,
                    :locomocion,
                    :comida,
                    :alojamiento
                )
        """;

        return _jdbi.withHandle(handle -> 
            {
                Update query = handle.createUpdate(sql)
                .bind("nombre", evento.getNombre())
                .bind("videojuego", evento.getVideojuego())
                .bind("categoria", evento.getCategoria())
                .bind("modalidad", evento.getModalidad())
                .bind("estado", evento.getEstado())
                .bind("usuario_creador", evento.getUsuario_creador());

                bindNullable(query, "descripcion", evento.getDescripcion(), Types.VARCHAR);
                bindNullable(query, "ubicacion", evento.getUbicacion(), Types.VARCHAR);
                bindNullable(query, "url_evento", evento.getUrl_evento(), Types.VARCHAR);
                bindDetalle(query, evento);

                if (evento.getFecha_inicio() != null) {
                    query.bind("fecha_inicio", Timestamp.valueOf(evento.getFecha_inicio()));
                } else {
                    query.bindNull("fecha_inicio", Types.TIMESTAMP);
                }

                if (evento.getFecha_fin() != null) {
                    query.bind("fecha_fin", Timestamp.valueOf(evento.getFecha_fin()));
                } else {
                    query.bindNull("fecha_fin", Types.TIMESTAMP);
                }

                return query
                    .executeAndReturnGeneratedKeys("id_evento")
                    .mapTo(int.class)
                    .one();
            }
        );
    }

    @Override
    public int update(EventoModel evento) {
        return _jdbi.withHandle(handle -> {
            Update query = handle.createUpdate("""
                UPDATE DUOCPLAY.EVENTO
                SET NOMBRE = :nombre,
                DESCRIPCION = :descripcion,
                VIDEOJUEGO = :videojuego,
                CATEGORIA = :categoria,
                MODALIDAD = :modalidad,
                UBICACION = :ubicacion,
                URL_EVENTO = :url_evento,
                FECHA_INICIO = :fecha_inicio,
                FECHA_FIN = :fecha_fin,
                DIRECCION = :direccion,
                ORGANIZADORES = :organizadores,
                EXPOSITORES = :expositores,
                ESTACIONAMIENTO = :estacionamiento,
                LOCOMOCION = :locomocion,
                COMIDA = :comida,
                ALOJAMIENTO = :alojamiento
                WHERE ID_EVENTO = :id_evento
            """)
            .bind("nombre", evento.getNombre())
            .bind("videojuego", evento.getVideojuego())
            .bind("categoria", evento.getCategoria())
            .bind("modalidad", evento.getModalidad())
            .bind("id_evento", evento.getId_evento());

            bindNullable(query,"descripcion",evento.getDescripcion(),Types.VARCHAR);
            bindNullable(query,"ubicacion",evento.getUbicacion(),Types.VARCHAR);
            bindNullable(query,"url_evento",evento.getUrl_evento(),Types.VARCHAR);
            bindDetalle(query, evento);

            query.bind("fecha_inicio",Timestamp.valueOf(evento.getFecha_inicio()));

            if (evento.getFecha_fin() != null) {
                query.bind("fecha_fin", Timestamp.valueOf(evento.getFecha_fin()));
            } else {
                query.bindNull("fecha_fin", Types.TIMESTAMP);
            }

            return query.execute();
        });
    }

    @Override
    public int desactivate(int id_evento) {
        String sql = """
        UPDATE DUOCPLAY.EVENTO
        SET ESTADO = :estado
        WHERE ID_EVENTO = :id_evento
        """;

        return _jdbi.withHandle(handle ->
            handle.createUpdate(sql)
            .bind("estado", EventoModel.EstadoEvento.INACTIVO)
            .bind("id_evento", id_evento)
            .execute()
        );
    }
    
    // DATOS DEL DETALLE DEL EVENTO (direccion, organizadores, expositores y servicios)
    private void bindDetalle(Update query, EventoModel evento) {

        bindNullable(query, "direccion", evento.getDireccion(), Types.VARCHAR);
        bindNullable(query, "organizadores", evento.getOrganizadores(), Types.VARCHAR);
        bindNullable(query, "expositores", evento.getExpositores(), Types.VARCHAR);

        query.bind("estacionamiento", evento.isEstacionamiento() ? 1 : 0);
        query.bind("locomocion", evento.isLocomocion() ? 1 : 0);
        query.bind("comida", evento.isComida() ? 1 : 0);
        query.bind("alojamiento", evento.isAlojamiento() ? 1 : 0);
    }

    private void bindNullable(
            Update query,
            String parameter,
            String value,
            int sqlType) {

        if (value != null) {
            query.bind(parameter, value);
        } else {
            query.bindNull(parameter, sqlType);
        }
    }


    @Override
    public int createMultimedia(EventoMultimediaModel multimedia) {
        
        String sql = """
        INSERT INTO DUOCPLAY.EVENTO_MULTIMEDIA 
        (ID_EVENTO,TIPO,RUTA) 
        VALUES (:id_evento,:tipo,:ruta)
        """;

        return _jdbi.withHandle(handle ->
            handle.createUpdate(sql)
            .bind("id_evento", multimedia.getId_evento())
            .bind("tipo", multimedia.getTipo())
            .bind("ruta", multimedia.getRuta())
            .executeAndReturnGeneratedKeys("ID_MULTIMEDIA")
            .mapTo(int.class)
            .one()
        );
    }

    @Override
    public Optional<EventoMultimediaModel> getMultimediaById(int id_multimedia) {

        String sql = """
            SELECT *
            FROM DUOCPLAY.EVENTO_MULTIMEDIA
            WHERE ID_MULTIMEDIA = :id_multimedia
        """;

        return _jdbi.withHandle(handle ->
            handle.createQuery(sql)
            .bind("id_multimedia", id_multimedia)
            .mapToBean(EventoMultimediaModel.class)
            .findOne()
        );
    }


    @Override
    public List<EventoMultimediaModel> getMultimediaByEvento(int id_evento) {
        
        String sql = """
        SELECT * FROM DUOCPLAY.EVENTO_MULTIMEDIA
        WHERE ID_EVENTO = :id_evento
        ORDER BY FECHA_CREACION DESC
        """;

        return _jdbi.withHandle(handle ->
            handle.createQuery(sql)
            .bind("id_evento", id_evento)
            .mapToBean(EventoMultimediaModel.class)
            .list()
        );
    }


    @Override
    public int createComentarioEvento(ComentarioEventoModel comentario) {
        String sql = """
            INSERT INTO DUOCPLAY.COMENTARIO_EVENTO (
                ID_EVENTO, USERNAME, CONTENIDO, PUNTUACION, ESTADO
            ) VALUES (
                :id_evento, :username, :contenido, :puntuacion, :estado
            )
        """;

        return _jdbi.withHandle(handle ->
            handle.createUpdate(sql)
                .bind("id_evento", comentario.getId_evento())
                .bind("username", comentario.getUsername())
                .bind("contenido", comentario.getContenido())
                .bind("puntuacion", comentario.getPuntuacion())
                .bind("estado", ComentarioEventoModel.EstadoComentario.VISIBLE)
                .executeAndReturnGeneratedKeys("ID_COMENTARIO")
                .mapTo(int.class)
                .one()
        );
    }


    @Override
    public Optional<ComentarioEventoModel> getComentarioEventoById(int id_comentario) {
        String sql = """
            SELECT *
            FROM DUOCPLAY.COMENTARIO_EVENTO
            WHERE ID_COMENTARIO = :id_comentario
        """;

        return _jdbi.withHandle(handle ->
            handle.createQuery(sql)
                .bind("id_comentario", id_comentario)
                .mapToBean(ComentarioEventoModel.class)
                .findOne()
        );
    }


    @Override
    public Optional<ComentarioEventoModel> getComentarioEventoByUsuario(int id_evento, String username) {
        String sql = """
        SELECT *
        FROM DUOCPLAY.COMENTARIO_EVENTO
        WHERE ID_EVENTO = :id_evento
        AND USERNAME = :username
        """;

        return _jdbi.withHandle(handle ->
        handle.createQuery(sql)
            .bind("id_evento", id_evento)
            .bind("username", username)
            .mapToBean(ComentarioEventoModel.class)
            .findOne()
        );
    }


    @Override
    public List<ComentarioEventoModel> getComentariosEvento(int id_evento) {
        String sql = """
            SELECT *
            FROM DUOCPLAY.COMENTARIO_EVENTO
            WHERE ID_EVENTO = :id_evento
            AND ESTADO = :estado
            ORDER BY FECHA_CREACION DESC
        """;

        // Solo se muestran los comentarios que no han sido ocultados por moderacion
        return _jdbi.withHandle(handle ->
            handle.createQuery(sql)
                .bind("id_evento", id_evento)
                .bind("estado", ComentarioEventoModel.EstadoComentario.VISIBLE)
                .mapToBean(ComentarioEventoModel.class)
                .list()
        );
    }


    // MODERACION: LISTAR TODOS LOS COMENTARIOS
    @Override
    public List<ComentarioEventoModel> getAllComentarios() {
        String sql = """
            SELECT *
            FROM DUOCPLAY.COMENTARIO_EVENTO
            ORDER BY FECHA_CREACION DESC
        """;

        return _jdbi.withHandle(handle ->
            handle.createQuery(sql)
                .mapToBean(ComentarioEventoModel.class)
                .list()
        );
    }


    // MODERACION: CAMBIAR ESTADO DEL COMENTARIO
    @Override
    public int updateEstadoComentario(int id_comentario, ComentarioEventoModel.EstadoComentario estado) {
        String sql = """
            UPDATE DUOCPLAY.COMENTARIO_EVENTO
            SET ESTADO = :estado
            WHERE ID_COMENTARIO = :id_comentario
        """;

        return _jdbi.withHandle(handle ->
            handle.createUpdate(sql)
                .bind("estado", estado)
                .bind("id_comentario", id_comentario)
                .execute()
        );
    }


}
