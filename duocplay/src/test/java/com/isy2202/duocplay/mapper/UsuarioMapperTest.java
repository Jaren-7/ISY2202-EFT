package com.isy2202.duocplay.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import com.isy2202.duocplay.dto.request.UsuarioRequestDTO;
import com.isy2202.duocplay.model.UsuarioModel;

class UsuarioMapperTest {

    private final UsuarioMapper _mapper = Mappers.getMapper(UsuarioMapper.class);

    @Test
    void toEntityCreateNoCopiaPasswordNiRol() {
        UsuarioRequestDTO.Create request = UsuarioRequestDTO.Create.builder()
            .nombre("Gamer").username("gamer").email("gamer@duocplay.cl").password("Clave123").build();

        UsuarioModel usuario = _mapper.toEntityCreate(request);

        assertEquals("gamer", usuario.getUsername());
        assertNull(usuario.getPassword_hash());
        assertNull(usuario.getRol());
    }

    @Test
    void updateNoPermiteCambiarUsernameNiRol() {
        UsuarioModel usuario = new UsuarioModel();
        usuario.setUsername("gamer");
        usuario.setRol(UsuarioModel.RolUsuario.USUARIO);

        UsuarioRequestDTO.Update request = UsuarioRequestDTO.Update.builder().id_usuario(1).nombre("Nuevo").email("n@duocplay.cl").build();
        _mapper.updateEntity(request, usuario);

        assertEquals("gamer", usuario.getUsername());
        assertEquals(UsuarioModel.RolUsuario.USUARIO, usuario.getRol());
        assertEquals("Nuevo", usuario.getNombre());
        assertEquals(1, _mapper.toEntityUpdate(request).getId_usuario());
    }

    @Test
    void convierteModeloAResponse() {
        UsuarioModel usuario = new UsuarioModel();
        usuario.setId_usuario(3);
        usuario.setRol(UsuarioModel.RolUsuario.ADMIN);

        assertEquals(3L, _mapper.toResponse(usuario).getId_usuario());
        assertEquals("ADMIN", _mapper.toResponse(usuario).getRol());
        assertEquals(1, _mapper.toResponseList(List.of(usuario)).size());
    }
}
