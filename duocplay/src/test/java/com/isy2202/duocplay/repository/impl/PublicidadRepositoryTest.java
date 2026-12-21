package com.isy2202.duocplay.repository.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;

import org.jdbi.v3.core.Jdbi;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;

import com.isy2202.duocplay.model.PublicidadModel;

class PublicidadRepositoryTest {

    private PublicidadRepository _repo;

    @BeforeEach
    void setUp() throws Exception {
        Jdbi jdbi = Jdbi.create("jdbc:h2:mem:publicidad_repo;MODE=Oracle;DB_CLOSE_DELAY=-1");

        String schema = new ClassPathResource("schema.sql").getContentAsString(StandardCharsets.UTF_8);
        jdbi.useHandle(handle -> handle.createScript(schema).execute());

        _repo = new PublicidadRepository(jdbi);
    }

    private PublicidadModel nuevaPublicidad(String empresa, PublicidadModel.SeccionPublicidad seccion, Integer id_evento) {
        PublicidadModel publicidad = new PublicidadModel();
        publicidad.setUsername_empresa(empresa);
        publicidad.setMarca("Marca " + empresa);
        publicidad.setSeccion(seccion);
        publicidad.setId_evento(id_evento);
        publicidad.setEstado(PublicidadModel.EstadoPublicidad.ACTIVA);
        return publicidad;
    }

    @Test
    void createYGetByIdConCamposOpcionalesNulos() {
        int id = _repo.create(nuevaPublicidad("empresa1", PublicidadModel.SeccionPublicidad.INICIO, null));

        PublicidadModel creada = _repo.getById(id).orElseThrow();

        assertEquals("Marca empresa1", creada.getMarca());
        assertEquals(PublicidadModel.SeccionPublicidad.INICIO, creada.getSeccion());
        assertNull(creada.getDescripcion());
        assertNull(creada.getUrl_sitio());
        assertNull(creada.getId_evento());
        assertFalse(_repo.getById(999).isPresent());
    }

    @Test
    void createConTodosLosCamposLosGuarda() {
        PublicidadModel publicidad = nuevaPublicidad("empresa1", PublicidadModel.SeccionPublicidad.EVENTOS, 3);
        publicidad.setDescripcion("Perifericos gamer");
        publicidad.setUrl_sitio("https://marca.cl");

        PublicidadModel creada = _repo.getById(_repo.create(publicidad)).orElseThrow();

        assertEquals("Perifericos gamer", creada.getDescripcion());
        assertEquals("https://marca.cl", creada.getUrl_sitio());
        assertEquals(3, creada.getId_evento());
    }

    @Test
    void consultasPorEmpresaSeccionYEventoSoloTraenActivas() {
        _repo.create(nuevaPublicidad("empresa1", PublicidadModel.SeccionPublicidad.INICIO, 1));
        int inactiva = _repo.create(nuevaPublicidad("empresa1", PublicidadModel.SeccionPublicidad.INICIO, 1));
        _repo.create(nuevaPublicidad("empresa2", PublicidadModel.SeccionPublicidad.EVENTOS, 2));

        assertEquals(1, _repo.updateEstado(inactiva, PublicidadModel.EstadoPublicidad.INACTIVA));

        // La empresa ve toda su publicidad, incluso la inactiva
        assertEquals(2, _repo.getByEmpresa("empresa1").size());

        // En el sitio solo se muestra la publicidad activa
        assertEquals(1, _repo.getActivasBySeccion(PublicidadModel.SeccionPublicidad.INICIO).size());
        assertEquals(1, _repo.getActivasBySeccion(PublicidadModel.SeccionPublicidad.EVENTOS).size());
        assertEquals(1, _repo.getActivasByEvento(1).size());
        assertTrue(_repo.getActivasByEvento(5).isEmpty());
    }
}
