package com.isy2202.duocplay.repository.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

import org.jdbi.v3.core.Jdbi;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;

import com.isy2202.duocplay.model.UsuarioModel;

class UsuarioRepositoryTest {

    private UsuarioRepository _repo;

    @BeforeEach
    void setUp() throws Exception {
        Jdbi jdbi = Jdbi.create("jdbc:h2:mem:usuario_repo;MODE=Oracle;DB_CLOSE_DELAY=-1");

        String schema = new ClassPathResource("schema.sql").getContentAsString(StandardCharsets.UTF_8);
        jdbi.useHandle(handle -> handle.createScript(schema).execute());

        _repo = new UsuarioRepository(jdbi);
    }

    private UsuarioModel nuevoUsuario(String username) {
        UsuarioModel usuario = new UsuarioModel();
        usuario.setNombre("Usuario " + username);
        usuario.setUsername(username);
        usuario.setEmail(username + "@duocplay.cl");
        usuario.setPassword_hash("$2a$10$hash");
        usuario.setRol(UsuarioModel.RolUsuario.USUARIO);
        usuario.setActivo(UsuarioModel.EstadoUsuario.ACTIVO);
        return usuario;
    }

    @Test
    void createYGetByIdRetornanUsuarioGuardado() {
        int id = _repo.create(nuevoUsuario("gamer1"));

        Optional<UsuarioModel> resultado = _repo.getById(id);

        assertTrue(resultado.isPresent());
        assertEquals("gamer1", resultado.get().getUsername());
        assertEquals(UsuarioModel.RolUsuario.USUARIO, resultado.get().getRol());
    }

    @Test
    void getByUsernameEncuentraUsuarioExistente() {
        _repo.create(nuevoUsuario("gamer2"));

        assertTrue(_repo.getByUsername("gamer2").isPresent());
        assertFalse(_repo.getByUsername("noexiste").isPresent());
    }

    @Test
    void getAllRetornaTodosLosUsuarios() {
        _repo.create(nuevoUsuario("a"));
        _repo.create(nuevoUsuario("b"));

        List<UsuarioModel> usuarios = _repo.getAll();

        assertEquals(2, usuarios.size());
    }

    @Test
    void updateModificaNombreYEmail() {
        int id = _repo.create(nuevoUsuario("gamer3"));

        UsuarioModel usuario = _repo.getById(id).orElseThrow();
        usuario.setNombre("Nombre Nuevo");
        usuario.setEmail("nuevo@duocplay.cl");

        assertEquals(1, _repo.update(usuario));
        assertEquals("Nombre Nuevo", _repo.getById(id).orElseThrow().getNombre());
    }

    @Test
    void desactivateCambiaEstadoAInactivo() {
        int id = _repo.create(nuevoUsuario("gamer4"));

        assertEquals(1, _repo.desactivate(id));
        assertEquals(UsuarioModel.EstadoUsuario.INACTIVO, _repo.getById(id).orElseThrow().getActivo());
    }

    @Test
    void updateGuardaDatosDelPerfil() {
        int id = _repo.create(nuevoUsuario("gamer5"));

        UsuarioModel usuario = _repo.getById(id).orElseThrow();
        usuario.setJuegos_interes("Valorant, LoL");
        usuario.setAvatar("/img/avatares/avatar.png");
        usuario.setNotificar_eventos(true);

        assertEquals(1, _repo.update(usuario));

        UsuarioModel actualizado = _repo.getById(id).orElseThrow();
        assertEquals("Valorant, LoL", actualizado.getJuegos_interes());
        assertEquals("/img/avatares/avatar.png", actualizado.getAvatar());
        assertTrue(actualizado.isNotificar_eventos());
        assertFalse(actualizado.isNotificar_promociones());

        // Quitar los juegos de interes deja el campo nulo
        actualizado.setJuegos_interes(null);
        actualizado.setNotificar_promociones(true);
        _repo.update(actualizado);

        assertEquals(null, _repo.getById(id).orElseThrow().getJuegos_interes());
        assertTrue(_repo.getById(id).orElseThrow().isNotificar_promociones());
    }
}
