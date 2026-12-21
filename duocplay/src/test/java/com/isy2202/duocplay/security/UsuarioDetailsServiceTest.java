package com.isy2202.duocplay.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.isy2202.duocplay.model.UsuarioModel;
import com.isy2202.duocplay.repository.interfaces.IUsuarioRepository;

@ExtendWith(MockitoExtension.class)
class UsuarioDetailsServiceTest {

    @Mock
    private IUsuarioRepository _repo;

    @InjectMocks
    private UsuarioDetailsService _service;

    @Test
    void cargaUsuarioExistente() {
        UsuarioModel usuario = new UsuarioModel();
        usuario.setUsername("admin");
        usuario.setRol(UsuarioModel.RolUsuario.ADMIN);
        when(_repo.getByUsername("admin")).thenReturn(Optional.of(usuario));

        assertEquals("admin", _service.loadUserByUsername("admin").getUsername());
    }

    @Test
    void usuarioInexistenteLanzaExcepcion() {
        when(_repo.getByUsername("nadie")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () -> _service.loadUserByUsername("nadie"));
    }
}
