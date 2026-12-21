package com.isy2202.duocplay.service.impl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import org.springframework.stereotype.Service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.multipart.MultipartFile;

import com.isy2202.duocplay.dto.request.UsuarioRequestDTO;
import com.isy2202.duocplay.dto.request.UsuarioRequestDTO.Create;
import com.isy2202.duocplay.dto.response.UsuarioResponseDTO;
import com.isy2202.duocplay.mapper.UsuarioMapper;
import com.isy2202.duocplay.model.UsuarioModel;
import com.isy2202.duocplay.model.UsuarioModel.EstadoUsuario;
import com.isy2202.duocplay.model.UsuarioModel.RolUsuario;
import com.isy2202.duocplay.repository.interfaces.IUsuarioRepository;
import com.isy2202.duocplay.service.interfaces.IUsuarioService;

@Service 
public class UsuarioService implements IUsuarioService {

    private static final long TAMANO_MAXIMO_AVATAR = 2L * 1024 * 1024;
    private static final List<String> EXTENSIONES_AVATAR = List.of("jpg", "jpeg", "png", "webp");
    private static final String MENSAJE_NO_EXISTE = "El usuario no existe";

    private final IUsuarioRepository _repo;
    private final UsuarioMapper _mapper;
    private final PasswordEncoder _passwordEncoder;

    public UsuarioService(IUsuarioRepository repo, UsuarioMapper mapper, PasswordEncoder passwordEncoder) {
        _repo = repo;
        _mapper = mapper;
        _passwordEncoder = passwordEncoder;
    }

    @Override
    public int crearUsuario(Create request) {
        if (_repo.getByUsername(request.getUsername()).isPresent()) {
            throw new RuntimeException("El Usuario ya existe");
        }

        UsuarioModel usuario = _mapper.toEntityCreate(request);

        usuario.setPassword_hash(_passwordEncoder.encode(request.getPassword()));

        // Solo se permite registrarse como USUARIO o EMPRESA, nunca con un rol administrativo
        if ("EMPRESA".equals(request.getTipo_cuenta())) {
            usuario.setRol(RolUsuario.EMPRESA);
        } else {
            usuario.setRol(RolUsuario.USUARIO);
        }

        usuario.setActivo(EstadoUsuario.ACTIVO);

        return _repo.create(usuario);

    }

    @Override
    public List<UsuarioResponseDTO> getAll() {
        List<UsuarioModel> usuarios = _repo.getAll();
        return _mapper.toResponseList(usuarios);    
    }

    @Override
    public UsuarioResponseDTO buscarUsuarioId(int id_usuario) {
        UsuarioModel usuario = _repo.getById(id_usuario).orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        return _mapper.toResponse(usuario); 
    }

    @Override 
    public UsuarioResponseDTO actualizarUsuario(UsuarioRequestDTO.Update request) {

        UsuarioModel usuario = _repo.getById(request.getId_usuario()).orElseThrow(() -> new RuntimeException(MENSAJE_NO_EXISTE));
        
        _mapper.updateEntity(request, usuario);

        int filasActualizadas = _repo.update(usuario);

        if (filasActualizadas == 0) {
            throw new RuntimeException("No se pudo actualizar el usuario");
        }

        return _mapper.toResponse(usuario);
    }

    @Override 
    public void desactivarUsuario(int id_usuario) {
        
        UsuarioModel usuario = _repo.getById(id_usuario).orElseThrow(() -> new RuntimeException(MENSAJE_NO_EXISTE));

        if (usuario.getActivo() == UsuarioModel.EstadoUsuario.INACTIVO) {
            throw new RuntimeException("El usuario ya se encuentra inactivo");
        }

        int filasActualizadas = _repo.desactivate(id_usuario);

        if (filasActualizadas == 0) {
            throw new RuntimeException("No se pudo desactivar el usuario");
        }
    }

    // PERFIL DEL USUARIO AUTENTICADO
    @Override
    public UsuarioResponseDTO obtenerPerfil(String username) {
        UsuarioModel usuario = _repo.getByUsername(username).orElseThrow(() -> new RuntimeException(MENSAJE_NO_EXISTE));
        return _mapper.toResponse(usuario);
    }

    @Override
    public UsuarioResponseDTO actualizarPerfil(String username, UsuarioRequestDTO.Perfil request, MultipartFile avatar) {

        UsuarioModel usuario = _repo.getByUsername(username).orElseThrow(() -> new RuntimeException(MENSAJE_NO_EXISTE));

        usuario.setNombre(request.getNombre().trim());
        usuario.setEmail(request.getEmail().trim());
        usuario.setJuegos_interes(request.getJuegos_interes() == null || request.getJuegos_interes().isBlank()
            ? null
            : request.getJuegos_interes().trim());
        usuario.setNotificar_eventos(request.isNotificar_eventos());
        usuario.setNotificar_promociones(request.isNotificar_promociones());

        // El avatar es opcional, solo se cambia si se sube una imagen
        if (avatar != null && !avatar.isEmpty()) {
            usuario.setAvatar(guardarAvatar(avatar));
        }

        int filasActualizadas = _repo.update(usuario);

        if (filasActualizadas == 0) {
            throw new RuntimeException("No se pudo actualizar el perfil");
        }

        return _mapper.toResponse(usuario);
    }

    // GUARDAR AVATAR (solo imagenes de hasta 2 MB)
    private String guardarAvatar(MultipartFile avatar) {

        if (avatar.getSize() > TAMANO_MAXIMO_AVATAR) {
            throw new RuntimeException("El avatar supera el tamaño máximo de 2 MB");
        }

        String nombre_original = avatar.getOriginalFilename();

        if (nombre_original == null || !nombre_original.contains(".")) {
            throw new RuntimeException("El avatar no tiene una extensión válida");
        }

        String extension = nombre_original.substring(nombre_original.lastIndexOf(".") + 1).toLowerCase(Locale.ROOT);

        String content_type = avatar.getContentType();

        if (!EXTENSIONES_AVATAR.contains(extension) || content_type == null || !content_type.startsWith("image/")) {
            throw new RuntimeException("El avatar debe ser una imagen JPG, PNG o WEBP");
        }

        // Se genera un nombre aleatorio para no usar el nombre enviado por el usuario
        String nombre_archivo = UUID.randomUUID() + "." + extension;

        Path directorio = Path.of("src/main/resources/static/img/avatares");

        try {
            Files.createDirectories(directorio);
            Files.copy(avatar.getInputStream(), directorio.resolve(nombre_archivo), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new RuntimeException("No se pudo guardar el avatar", e);
        }

        return "/img/avatares/" + nombre_archivo;
    }
}
