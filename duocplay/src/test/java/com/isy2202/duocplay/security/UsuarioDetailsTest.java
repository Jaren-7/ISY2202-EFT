package com.isy2202.duocplay.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.isy2202.duocplay.model.UsuarioModel;

class UsuarioDetailsTest {

    private UsuarioModel usuario(UsuarioModel.RolUsuario rol, UsuarioModel.EstadoUsuario estado) {
        UsuarioModel usuario = new UsuarioModel();
        usuario.setUsername("gamer");
        usuario.setPassword_hash("hash");
        usuario.setRol(rol);
        usuario.setActivo(estado);
        return usuario;
    }

    @Test
    void entregaDatosYRolConPrefijo() {
        UsuarioDetails details = new UsuarioDetails(usuario(UsuarioModel.RolUsuario.ORGANIZADOR, UsuarioModel.EstadoUsuario.ACTIVO));

        assertEquals("gamer", details.getUsername());
        assertEquals("hash", details.getPassword());
        assertEquals("ROLE_ORGANIZADOR", details.getAuthorities().iterator().next().getAuthority());
        assertTrue(details.isEnabled());
        assertTrue(details.isAccountNonExpired());
        assertTrue(details.isAccountNonLocked());
        assertTrue(details.isCredentialsNonExpired());
    }

    @Test
    void usuarioInactivoNoEstaHabilitado() {
        UsuarioDetails details = new UsuarioDetails(usuario(UsuarioModel.RolUsuario.USUARIO, UsuarioModel.EstadoUsuario.INACTIVO));

        assertFalse(details.isEnabled());
    }
}
