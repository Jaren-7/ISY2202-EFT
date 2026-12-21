package com.isy2202.duocplay.service.impl;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import org.junit.jupiter.api.AfterEach;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.isy2202.duocplay.dto.request.UsuarioRequestDTO;
import com.isy2202.duocplay.dto.response.UsuarioResponseDTO;
import com.isy2202.duocplay.mapper.UsuarioMapper;
import com.isy2202.duocplay.model.UsuarioModel;
import com.isy2202.duocplay.repository.interfaces.IUsuarioRepository;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private IUsuarioRepository _repo;

    private final PasswordEncoder _encoder = new BCryptPasswordEncoder();

    private UsuarioService _service;

    @BeforeEach
    void setUp() {
        _service = new UsuarioService(_repo, Mappers.getMapper(UsuarioMapper.class), _encoder);
    }

    private UsuarioModel usuario(int id, UsuarioModel.EstadoUsuario estado) {
        UsuarioModel usuario = new UsuarioModel();
        usuario.setId_usuario(id);
        usuario.setNombre("Gamer");
        usuario.setUsername("gamer");
        usuario.setEmail("gamer@duocplay.cl");
        usuario.setRol(UsuarioModel.RolUsuario.USUARIO);
        usuario.setActivo(estado);
        return usuario;
    }

    @Test
    void crearUsuarioGuardaPasswordEncriptadaYRolUsuario() {
        UsuarioRequestDTO.Create request = UsuarioRequestDTO.Create.builder()
            .nombre("Gamer").username("gamer").email("gamer@duocplay.cl").password("Clave123")
            .build();

        when(_repo.getByUsername("gamer")).thenReturn(Optional.empty());
        when(_repo.create(any())).thenReturn(10);

        assertEquals(10, _service.crearUsuario(request));

        ArgumentCaptor<UsuarioModel> captor = ArgumentCaptor.forClass(UsuarioModel.class);
        verify(_repo).create(captor.capture());

        UsuarioModel guardado = captor.getValue();
        // La contraseña nunca se guarda en texto plano
        assertNotEquals("Clave123", guardado.getPassword_hash());
        assertEquals(true, _encoder.matches("Clave123", guardado.getPassword_hash()));
        // Todo registro publico parte con el mismo rol, sin privilegios
        assertEquals(UsuarioModel.RolUsuario.USUARIO, guardado.getRol());
        assertEquals(UsuarioModel.EstadoUsuario.ACTIVO, guardado.getActivo());
    }

    @Test
    void crearUsuarioDuplicadoLanzaError() {
        UsuarioRequestDTO.Create request = UsuarioRequestDTO.Create.builder().username("gamer").build();
        when(_repo.getByUsername("gamer")).thenReturn(Optional.of(new UsuarioModel()));

        assertThrows(RuntimeException.class, () -> _service.crearUsuario(request));
        verify(_repo, never()).create(any());
    }

    @Test
    void getAllNoExponeLaPassword() {
        UsuarioModel usuario = usuario(1, UsuarioModel.EstadoUsuario.ACTIVO);
        usuario.setPassword_hash("hash");
        when(_repo.getAll()).thenReturn(List.of(usuario));

        List<UsuarioResponseDTO> resultado = _service.getAll();

        assertEquals(1, resultado.size());
        assertEquals("gamer", resultado.get(0).getUsername());
    }

    @Test
    void buscarUsuarioIdExistenteYNoExistente() {
        when(_repo.getById(1)).thenReturn(Optional.of(usuario(1, UsuarioModel.EstadoUsuario.ACTIVO)));
        when(_repo.getById(2)).thenReturn(Optional.empty());

        assertEquals("gamer", _service.buscarUsuarioId(1).getUsername());
        assertThrows(RuntimeException.class, () -> _service.buscarUsuarioId(2));
    }

    @Test
    void actualizarUsuarioModificaDatos() {
        UsuarioRequestDTO.Update request = UsuarioRequestDTO.Update.builder()
            .id_usuario(1).nombre("Nuevo").email("nuevo@duocplay.cl").build();

        when(_repo.getById(1)).thenReturn(Optional.of(usuario(1, UsuarioModel.EstadoUsuario.ACTIVO)));
        when(_repo.update(any())).thenReturn(1);

        UsuarioResponseDTO response = _service.actualizarUsuario(request);

        assertEquals("Nuevo", response.getNombre());
        assertEquals("nuevo@duocplay.cl", response.getEmail());
    }

    @Test
    void actualizarUsuarioErrores() {
        UsuarioRequestDTO.Update request = UsuarioRequestDTO.Update.builder().id_usuario(1).build();

        when(_repo.getById(1)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> _service.actualizarUsuario(request));

        when(_repo.getById(1)).thenReturn(Optional.of(usuario(1, UsuarioModel.EstadoUsuario.ACTIVO)));
        when(_repo.update(any())).thenReturn(0);
        assertThrows(RuntimeException.class, () -> _service.actualizarUsuario(request));
    }

    @Test
    void desactivarUsuarioActivo() {
        when(_repo.getById(1)).thenReturn(Optional.of(usuario(1, UsuarioModel.EstadoUsuario.ACTIVO)));
        when(_repo.desactivate(1)).thenReturn(1);

        _service.desactivarUsuario(1);

        verify(_repo).desactivate(1);
    }

    @Test
    void desactivarUsuarioErrores() {
        when(_repo.getById(1)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> _service.desactivarUsuario(1));

        when(_repo.getById(2)).thenReturn(Optional.of(usuario(2, UsuarioModel.EstadoUsuario.INACTIVO)));
        assertThrows(RuntimeException.class, () -> _service.desactivarUsuario(2));

        when(_repo.getById(3)).thenReturn(Optional.of(usuario(3, UsuarioModel.EstadoUsuario.ACTIVO)));
        when(_repo.desactivate(3)).thenReturn(0);
        assertThrows(RuntimeException.class, () -> _service.desactivarUsuario(3));
    }

    // ===== REGISTRO DE EMPRESA Y PERFIL =====

    private final List<Path> _avataresCreados = new ArrayList<>();

    @AfterEach
    void limpiarAvatares() throws IOException {
        for (Path avatar : _avataresCreados) {
            Files.deleteIfExists(avatar);
        }
    }

    private UsuarioRequestDTO.Perfil perfil(String juegos) {
        return new UsuarioRequestDTO.Perfil(" Gamer Nuevo ", " nuevo@duocplay.cl ", juegos, true, false);
    }

    @Test
    void crearUsuarioEmpresaAsignaRolEmpresa() {
        UsuarioRequestDTO.Create request = UsuarioRequestDTO.Create.builder()
            .nombre("Marca").username("marca").email("marca@duocplay.cl").password("Clave123").tipo_cuenta("EMPRESA")
            .build();

        when(_repo.getByUsername("marca")).thenReturn(Optional.empty());
        when(_repo.create(any())).thenReturn(5);

        _service.crearUsuario(request);

        ArgumentCaptor<UsuarioModel> captor = ArgumentCaptor.forClass(UsuarioModel.class);
        verify(_repo).create(captor.capture());
        assertEquals(UsuarioModel.RolUsuario.EMPRESA, captor.getValue().getRol());
    }

    @Test
    void obtenerPerfilRetornaDatosOFallaSiNoExiste() {
        when(_repo.getByUsername("gamer")).thenReturn(Optional.of(usuario(1, UsuarioModel.EstadoUsuario.ACTIVO)));
        when(_repo.getByUsername("nadie")).thenReturn(Optional.empty());

        assertEquals("gamer", _service.obtenerPerfil("gamer").getUsername());
        assertThrows(RuntimeException.class, () -> _service.obtenerPerfil("nadie"));
    }

    @Test
    void actualizarPerfilSinAvatarGuardaDatosLimpios() {
        when(_repo.getByUsername("gamer")).thenReturn(Optional.of(usuario(1, UsuarioModel.EstadoUsuario.ACTIVO)));
        when(_repo.update(any())).thenReturn(1);

        UsuarioResponseDTO response = _service.actualizarPerfil("gamer", perfil(" Valorant "), null);

        assertEquals("Gamer Nuevo", response.getNombre());
        assertEquals("nuevo@duocplay.cl", response.getEmail());
        assertEquals("Valorant", response.getJuegos_interes());
        assertTrue(response.isNotificar_eventos());
        assertNull(response.getAvatar());

        // Juegos en blanco quedan nulos y un archivo vacio no cambia el avatar
        MockMultipartFile vacio = new MockMultipartFile("archivo_avatar", "", "image/png", new byte[0]);
        assertNull(_service.actualizarPerfil("gamer", perfil("  "), vacio).getJuegos_interes());
        assertNull(_service.actualizarPerfil("gamer", perfil(null), null).getJuegos_interes());
    }

    @Test
    void actualizarPerfilConAvatarValidoLoGuardaConNombreAleatorio() {
        when(_repo.getByUsername("gamer")).thenReturn(Optional.of(usuario(1, UsuarioModel.EstadoUsuario.ACTIVO)));
        when(_repo.update(any())).thenReturn(1);

        MockMultipartFile avatar = new MockMultipartFile("archivo_avatar", "mi foto.PNG", "image/png", new byte[] {1, 2, 3});

        UsuarioResponseDTO response = _service.actualizarPerfil("gamer", perfil(null), avatar);

        assertTrue(response.getAvatar().startsWith("/img/avatares/"));
        assertTrue(response.getAvatar().endsWith(".png"));
        assertFalse(response.getAvatar().contains("mi foto"));

        Path archivo = Path.of("src/main/resources/static", response.getAvatar());
        _avataresCreados.add(archivo);
        assertTrue(Files.exists(archivo));
    }

    @Test
    void actualizarPerfilRechazaAvataresNoPermitidos() {
        when(_repo.getByUsername("gamer")).thenReturn(Optional.of(usuario(1, UsuarioModel.EstadoUsuario.ACTIVO)));

        MockMultipartFile ejecutable = new MockMultipartFile("archivo_avatar", "virus.exe", "application/octet-stream", new byte[] {1});
        MockMultipartFile disfrazado = new MockMultipartFile("archivo_avatar", "foto.png", "text/html", new byte[] {1});
        MockMultipartFile sinTipo = new MockMultipartFile("archivo_avatar", "foto.png", null, new byte[] {1});
        MockMultipartFile sinExtension = new MockMultipartFile("archivo_avatar", "foto", "image/png", new byte[] {1});
        MockMultipartFile sinNombre = new MockMultipartFile("archivo_avatar", null, "image/png", new byte[] {1});
        MockMultipartFile grande = new MockMultipartFile("archivo_avatar", "foto.png", "image/png", new byte[3 * 1024 * 1024]);

        for (MockMultipartFile archivo : List.of(ejecutable, disfrazado, sinTipo, sinExtension, sinNombre, grande)) {
            assertThrows(RuntimeException.class, () -> _service.actualizarPerfil("gamer", perfil(null), archivo));
        }

        verify(_repo, never()).update(any());
    }

    @Test
    void actualizarPerfilFallaSiNoSePuedeGuardarElAvatarOElUsuario() throws IOException {
        when(_repo.getByUsername("gamer")).thenReturn(Optional.of(usuario(1, UsuarioModel.EstadoUsuario.ACTIVO)));

        MultipartFile avatarConError = mock(MultipartFile.class);
        when(avatarConError.isEmpty()).thenReturn(false);
        when(avatarConError.getSize()).thenReturn(10L);
        when(avatarConError.getOriginalFilename()).thenReturn("foto.jpg");
        when(avatarConError.getContentType()).thenReturn("image/jpeg");
        when(avatarConError.getInputStream()).thenThrow(new IOException("disco lleno"));

        assertThrows(RuntimeException.class, () -> _service.actualizarPerfil("gamer", perfil(null), avatarConError));

        when(_repo.update(any())).thenReturn(0);
        assertThrows(RuntimeException.class, () -> _service.actualizarPerfil("gamer", perfil(null), null));
        assertThrows(RuntimeException.class, () -> _service.actualizarPerfil("nadie", perfil(null), null));
    }
}
