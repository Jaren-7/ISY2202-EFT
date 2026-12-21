package com.isy2202.duocplay.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.isy2202.duocplay.dto.response.ComentarioEventoResponseDTO;
import com.isy2202.duocplay.model.ComentarioEventoModel;
import com.isy2202.duocplay.service.interfaces.IEventoService;

// API PRIVADA PARA MODERAR COMENTARIOS OFENSIVOS O ILEGALES (SOLO ADMIN)
@RestController
@RequestMapping("/api/moderacion/comentarios")
public class ModeracionController {

    private final IEventoService _service;

    public ModeracionController(IEventoService service) {
        _service = service;
    }

    @GetMapping
    public ResponseEntity<List<ComentarioEventoResponseDTO>> ObtenerComentarios() {
        return ResponseEntity.ok(_service.obtenerComentariosModeracion());
    }

    @PutMapping("/{idcomentario}/ocultar")
    public ResponseEntity<ComentarioEventoResponseDTO> OcultarComentario(@PathVariable int idcomentario) {
        ComentarioEventoResponseDTO response = _service.moderarComentario(idcomentario, ComentarioEventoModel.EstadoComentario.OCULTO);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{idcomentario}/publicar")
    public ResponseEntity<ComentarioEventoResponseDTO> PublicarComentario(@PathVariable int idcomentario) {
        ComentarioEventoResponseDTO response = _service.moderarComentario(idcomentario, ComentarioEventoModel.EstadoComentario.VISIBLE);
        return ResponseEntity.ok(response);
    }
}
