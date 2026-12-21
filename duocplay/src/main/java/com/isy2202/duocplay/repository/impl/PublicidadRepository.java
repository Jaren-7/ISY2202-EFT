package com.isy2202.duocplay.repository.impl;

import java.sql.Types;
import java.util.List;
import java.util.Optional;

import org.jdbi.v3.core.Jdbi;
import org.jdbi.v3.core.statement.Update;
import org.springframework.stereotype.Repository;

import com.isy2202.duocplay.model.PublicidadModel;
import com.isy2202.duocplay.repository.interfaces.IPublicidadRepository;

@Repository
public class PublicidadRepository implements IPublicidadRepository {

    private final Jdbi _jdbi;

    public PublicidadRepository(Jdbi jdbi) {
        _jdbi = jdbi;
    }

    @Override
    public int create(PublicidadModel publicidad) {

        String sql = """
        INSERT INTO DUOCPLAY.PUBLICIDAD (
            USERNAME_EMPRESA, MARCA, DESCRIPCION, URL_SITIO, SECCION, ID_EVENTO, ESTADO
        ) VALUES (
            :username_empresa, :marca, :descripcion, :url_sitio, :seccion, :id_evento, :estado
        )
        """;

        return _jdbi.withHandle(handle -> {
            Update query = handle.createUpdate(sql)
                .bind("username_empresa", publicidad.getUsername_empresa())
                .bind("marca", publicidad.getMarca())
                .bind("seccion", publicidad.getSeccion())
                .bind("estado", publicidad.getEstado());

            if (publicidad.getDescripcion() != null) {
                query.bind("descripcion", publicidad.getDescripcion());
            } else {
                query.bindNull("descripcion", Types.VARCHAR);
            }

            if (publicidad.getUrl_sitio() != null) {
                query.bind("url_sitio", publicidad.getUrl_sitio());
            } else {
                query.bindNull("url_sitio", Types.VARCHAR);
            }

            if (publicidad.getId_evento() != null) {
                query.bind("id_evento", publicidad.getId_evento());
            } else {
                query.bindNull("id_evento", Types.INTEGER);
            }

            return query
                .executeAndReturnGeneratedKeys("ID_PUBLICIDAD")
                .mapTo(int.class)
                .one();
        });
    }

    @Override
    public Optional<PublicidadModel> getById(int id_publicidad) {

        String sql = """
        SELECT * FROM DUOCPLAY.PUBLICIDAD
        WHERE ID_PUBLICIDAD = :id_publicidad
        """;

        return _jdbi.withHandle(handle ->
            handle.createQuery(sql)
            .bind("id_publicidad", id_publicidad)
            .mapToBean(PublicidadModel.class)
            .findOne()
        );
    }

    @Override
    public List<PublicidadModel> getByEmpresa(String username_empresa) {

        String sql = """
        SELECT * FROM DUOCPLAY.PUBLICIDAD
        WHERE USERNAME_EMPRESA = :username_empresa
        ORDER BY FECHA_CREACION DESC
        """;

        return _jdbi.withHandle(handle ->
            handle.createQuery(sql)
            .bind("username_empresa", username_empresa)
            .mapToBean(PublicidadModel.class)
            .list()
        );
    }

    @Override
    public List<PublicidadModel> getActivasBySeccion(PublicidadModel.SeccionPublicidad seccion) {

        String sql = """
        SELECT * FROM DUOCPLAY.PUBLICIDAD
        WHERE SECCION = :seccion
        AND ESTADO = :estado
        ORDER BY FECHA_CREACION DESC
        """;

        return _jdbi.withHandle(handle ->
            handle.createQuery(sql)
            .bind("seccion", seccion)
            .bind("estado", PublicidadModel.EstadoPublicidad.ACTIVA)
            .mapToBean(PublicidadModel.class)
            .list()
        );
    }

    @Override
    public List<PublicidadModel> getActivasByEvento(int id_evento) {

        String sql = """
        SELECT * FROM DUOCPLAY.PUBLICIDAD
        WHERE ID_EVENTO = :id_evento
        AND ESTADO = :estado
        ORDER BY MARCA ASC
        """;

        return _jdbi.withHandle(handle ->
            handle.createQuery(sql)
            .bind("id_evento", id_evento)
            .bind("estado", PublicidadModel.EstadoPublicidad.ACTIVA)
            .mapToBean(PublicidadModel.class)
            .list()
        );
    }

    @Override
    public int updateEstado(int id_publicidad, PublicidadModel.EstadoPublicidad estado) {

        String sql = """
        UPDATE DUOCPLAY.PUBLICIDAD
        SET ESTADO = :estado
        WHERE ID_PUBLICIDAD = :id_publicidad
        """;

        return _jdbi.withHandle(handle ->
            handle.createUpdate(sql)
            .bind("estado", estado)
            .bind("id_publicidad", id_publicidad)
            .execute()
        );
    }
}
