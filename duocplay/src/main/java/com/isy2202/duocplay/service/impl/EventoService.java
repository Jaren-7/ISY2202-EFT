package com.isy2202.duocplay.service.impl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.isy2202.duocplay.dto.request.EventoRequestDTO.Create;
import com.isy2202.duocplay.dto.request.EventoRequestDTO.Update;
import com.isy2202.duocplay.dto.response.ComentarioEventoResponseDTO;
import com.isy2202.duocplay.dto.response.EventoMultimediaResponseDTO;
import com.isy2202.duocplay.dto.response.EventoResponseDTO;
import com.isy2202.duocplay.mapper.EventoMapper;
import com.isy2202.duocplay.model.ComentarioEventoModel;
import com.isy2202.duocplay.model.EventoModel;
import com.isy2202.duocplay.model.EventoMultimediaModel;
import com.isy2202.duocplay.repository.interfaces.IEventoRepository;
import com.isy2202.duocplay.dto.request.ComentarioEventoRequestDTO;
import com.isy2202.duocplay.service.interfaces.IEventoService;

@Service 
public class EventoService implements IEventoService {

    private final IEventoRepository _repo;
    private final EventoMapper _mapper;

    public EventoService(IEventoRepository repo, EventoMapper mapper) {
        _repo = repo;
        _mapper = mapper;
    }

    @Override
    public EventoResponseDTO create(Create request, String usuario_creador) {

        if (usuario_creador == null || usuario_creador.isBlank()) {
            throw new RuntimeException("No se pudo identificar al usuario creador");    
        }

        EventoModel evento = _mapper.toEntityCreate(request);

        evento.setEstado(EventoModel.EstadoEvento.ACTIVO);
        evento.setUsuario_creador(usuario_creador);

        int id_evento = _repo.create(evento);

        EventoModel eventoCreado = _repo.getById(id_evento).orElseThrow(() -> new RuntimeException("No se pudo recuperar el evento creado"));

        return _mapper.toResponse(eventoCreado);
    }

    @Override
    public List<EventoResponseDTO> obtenerEventos() {
        List<EventoModel> eventos = _repo.getAll();
        return _mapper.toResponseList(eventos);
    }

    // EVENTOS DESTACADOS (mejor puntuados por la comunidad)
    @Override
    public List<EventoResponseDTO> obtenerEventosDestacados() {
        return _mapper.toResponseList(_repo.getDestacados());
    }

    @Override
    public EventoResponseDTO obtenerEventoId(int id_evento) {
        EventoModel evento = _repo.getById(id_evento).orElseThrow(() -> new RuntimeException("El evento no existe"));
        return _mapper.toResponse(evento);
    }

    @Override
    public EventoResponseDTO actualizarEvento(Update request) {
    
        EventoModel evento = _repo.getById(request.getId_evento()).orElseThrow(() -> new RuntimeException("El evento no existe"));

        _mapper.updateEntity(request, evento);

        int filasActualizadas = _repo.update(evento);

        if (filasActualizadas == 0) {
            throw new RuntimeException("No se pudo actualizar el evento");
        }

        return _mapper.toResponse(evento);
    }

    @Override
    public void desactivarEvento(int id_evento) {
        
        EventoModel evento = _repo.getById(id_evento).orElseThrow(() -> new RuntimeException("El evento no existe"));

        if (evento.getEstado() == EventoModel.EstadoEvento.INACTIVO) {
            throw new RuntimeException("El evento ya se encuentra inactivo");            
        }

        int filasActualizadas = _repo.desactivate(id_evento);

        if (filasActualizadas == 0) {
            throw new RuntimeException("No se pudo desactivar el evento");
        }
    }

    @Override
    public EventoMultimediaResponseDTO agregarMultimedia(int id_evento, MultipartFile archivo) {
        
        _repo.getById(id_evento).orElseThrow(() -> new RuntimeException("Ek evento no existe"));
        
        if (archivo == null || archivo.isEmpty()) {
            throw new RuntimeException("Debe seleccionar un achivo");
        }

        if (archivo.getSize() > 100 * 1024 * 1024) { 
            throw new RuntimeException("El archivo supera el tamaño maximo de 100 MB");
        }

        // obtener extension
        String nombre_original = archivo.getOriginalFilename();

        if(nombre_original == null || !nombre_original.contains(".")) {
            throw new RuntimeException("El archivo no tiene una extensión válida");
        }

        String extension = nombre_original.substring(nombre_original.lastIndexOf(".") + 1).toLowerCase();

        String tipo;
        String carpeta;

        if (List.of("jpg", "jpeg", "png", "gif", "webp").contains(extension)) {

            tipo = "IMAGEN";
            carpeta = "eventos";

        } else if (List.of("mp4", "webm", "mov").contains(extension)) {

            tipo = "VIDEO";
            carpeta = "videos";

        } else {
            throw new RuntimeException("Formato de archivo no permitido");
        }

        String content_type = archivo.getContentType();

        if (content_type == null ||
            (tipo.equals("IMAGEN") && !content_type.startsWith("image/")) ||
            (tipo.equals("VIDEO") && !content_type.startsWith("video/"))) {

            throw new RuntimeException("El tipo de archivo no es válido");
        }

        String nombre_archivo = UUID.randomUUID() + "." + extension;

        Path directorio = Path.of(
            "src/main/resources/static/img",
            carpeta
        );

        Path destino = directorio.resolve(nombre_archivo);

        try {

            Files.createDirectories(directorio);

            Files.copy(
                archivo.getInputStream(),
                destino,
                StandardCopyOption.REPLACE_EXISTING
            );

            EventoMultimediaModel multimedia = new EventoMultimediaModel();

            multimedia.setId_evento((int) id_evento);
            multimedia.setTipo(tipo);
            multimedia.setRuta("/img/" + carpeta + "/" + nombre_archivo);

            int id_multimedia = _repo.createMultimedia(multimedia);

            EventoMultimediaModel multimedia_creado = _repo
                .getMultimediaById(id_multimedia)
                .orElseThrow(() -> new RuntimeException(
                    "No se pudo recuperar el archivo multimedia"
                ));

            return _mapper.toMultimediaResponse(multimedia_creado);

        } catch (IOException | RuntimeException e) {

            try {
                Files.deleteIfExists(destino);
            } catch (IOException ignored) {
                // Se conserva el error original      
            }

            throw new RuntimeException("Error al guardar el archivo multimedia: " + e.getMessage(), e);
        }
        
    }

    @Override
    public List<EventoMultimediaResponseDTO> obtenerMultimedia(int id_evento) {

    _repo.getById(id_evento)
        .orElseThrow(() -> new RuntimeException("El evento no existe"));

    List<EventoMultimediaModel> multimedia =
        _repo.getMultimediaByEvento(id_evento);

    return multimedia.stream()
        .map(_mapper::toMultimediaResponse)
        .toList();
}

    @Override
    public ComentarioEventoResponseDTO agregarComentarioEvento(int id_evento, ComentarioEventoRequestDTO request, String username) {
    
        _repo.getById(id_evento)
            .orElseThrow(() -> new RuntimeException("El evento no existe"));

        // Verificar usuario autenticado
        if (username == null || username.isBlank()) {
            throw new RuntimeException("No se pudo identificar al usuario");
        }

        // Validar que exista al menos un comentario o puntuación
        String contenido = request.getContenido();

        if (contenido != null) {
            contenido = contenido.trim();

            if (contenido.isEmpty()) {
                contenido = null;
            }
        }

        Integer puntuacion = request.getPuntuacion();

        if (contenido == null && puntuacion == null) {
            throw new RuntimeException("Debe ingresar un comentario o una puntuación");
        }

        if (_repo.getComentarioEventoByUsuario(id_evento, username).isPresent()) {
            throw new RuntimeException("Ya has comentado o puntuado este evento");
        }
        
        ComentarioEventoModel comentario = new ComentarioEventoModel();
        comentario.setId_evento(id_evento);
        comentario.setUsername(username);
        comentario.setContenido(contenido);
        comentario.setPuntuacion(puntuacion);

        int id_comentario = _repo.createComentarioEvento(comentario);
      
        ComentarioEventoModel comentarioCreado = _repo.getComentarioEventoById(id_comentario)
            .orElseThrow(() -> new RuntimeException("No se pudo recuperar el comentario creado"));

        return _mapper.toComentarioEventoResponse(comentarioCreado);
    }

    @Override
    public List<ComentarioEventoResponseDTO> obtenerComentariosEvento(int id_evento) {
        _repo.getById(id_evento).orElseThrow(() -> new RuntimeException("El evento no existe"));

        List<ComentarioEventoModel> comentarios = _repo.getComentariosEvento(id_evento);

        return comentarios.stream().map(_mapper::toComentarioEventoResponse).toList();
    }

    // MODERACION DE COMENTARIOS (ADMIN)
    @Override
    public List<ComentarioEventoResponseDTO> obtenerComentariosModeracion() {
        return _repo.getAllComentarios().stream().map(_mapper::toComentarioEventoResponse).toList();
    }

    @Override
    public ComentarioEventoResponseDTO moderarComentario(int id_comentario, ComentarioEventoModel.EstadoComentario estado) {

        if (estado == null) {
            throw new RuntimeException("Debe indicar el estado del comentario");
        }

        ComentarioEventoModel comentario = _repo.getComentarioEventoById(id_comentario)
            .orElseThrow(() -> new RuntimeException("El comentario no existe"));

        int filasActualizadas = _repo.updateEstadoComentario(id_comentario, estado);

        if (filasActualizadas == 0) {
            throw new RuntimeException("No se pudo moderar el comentario");
        }

        comentario.setEstado(estado);

        return _mapper.toComentarioEventoResponse(comentario);
    }
}
