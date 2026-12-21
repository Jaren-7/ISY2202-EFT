package com.isy2202.duocplay.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class UsuarioModelTest {

    @Test
    void rolesYEstadosDelUsuario() {
        UsuarioModel usuario = new UsuarioModel();
        usuario.setRol(UsuarioModel.RolUsuario.valueOf("ORGANIZADOR"));
        usuario.setActivo(UsuarioModel.EstadoUsuario.valueOf("ACTIVO"));

        assertEquals(UsuarioModel.RolUsuario.ORGANIZADOR, usuario.getRol());
        assertEquals(4, UsuarioModel.RolUsuario.values().length);
        assertEquals(2, UsuarioModel.EstadoUsuario.values().length);
    }
}
