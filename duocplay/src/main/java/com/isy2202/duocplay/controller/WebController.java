package com.isy2202.duocplay.controller;

import java.security.Principal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import com.isy2202.duocplay.model.ComentarioEventoModel;
import com.isy2202.duocplay.model.EventoModel;
import com.isy2202.duocplay.model.PublicidadModel;
import com.isy2202.duocplay.service.interfaces.IEventoService;
import com.isy2202.duocplay.service.interfaces.IPublicidadService;

import jakarta.validation.Valid;

import com.isy2202.duocplay.dto.request.ComentarioEventoRequestDTO;
import com.isy2202.duocplay.dto.request.EventoRequestDTO;
import com.isy2202.duocplay.dto.response.ComentarioEventoResponseDTO;
import com.isy2202.duocplay.dto.response.EventoMultimediaResponseDTO;
import com.isy2202.duocplay.dto.response.EventoResponseDTO;

@Controller
public class WebController {

    private static final String VISTA_FORM_EVENTO = "evento-form";
    private static final String REDIRECT_EVENTO = "redirect:/eventos/";
    private static final String REDIRECT_MODERACION = "redirect:/admin/comentarios";

    private final IEventoService _service;
    private final IPublicidadService _publicidadService;

    public WebController(IEventoService service, IPublicidadService publicidadService) {
        _service = service;
        _publicidadService = publicidadService;
    }

    @GetMapping("/")
    public String inicio(Model model) {

        LocalDateTime ahora = LocalDateTime.now();

        // PROXIMOS EVENTOS: activos que aun no comienzan, del mas cercano al mas lejano
        List<EventoResponseDTO> proximosEventos =
            _service.obtenerEventos().stream()

                .filter(evento ->
                    evento.getEstado() == EventoModel.EstadoEvento.ACTIVO
                )

                .filter(evento ->
                    evento.getFecha_inicio() != null && !evento.getFecha_inicio().isBefore(ahora)
                )

                .sorted(Comparator.comparing(EventoResponseDTO::getFecha_inicio))

                .limit(6)
                .toList();

        // EVENTOS DESTACADOS: mejor puntuados por la comunidad
        List<EventoResponseDTO> eventosDestacados =
            _service.obtenerEventosDestacados().stream()
                .limit(3)
                .toList();

        model.addAttribute("proximosEventos", proximosEventos);
        model.addAttribute("eventosDestacados", eventosDestacados);
        model.addAttribute("publicidad", _publicidadService.obtenerPublicidadSeccion(PublicidadModel.SeccionPublicidad.INICIO));

        return "index";
    }

    @GetMapping("/eventos")
    public String eventos(

            @RequestParam(required = false) String nombre,
            @RequestParam(required = false) String videojuego,
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) String modalidad,
            @RequestParam(required = false) String ubicacion,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,

            Model model) {

        List<EventoResponseDTO> eventos = _service.obtenerEventos().stream()

            // Mostrar solamente eventos activos
            .filter(evento ->
                evento.getEstado() == EventoModel.EstadoEvento.ACTIVO
            )

            // Aplicar filtros
            .filter(evento ->
                contiene(evento.getNombre(), nombre)
            )
            .filter(evento ->
                contiene(evento.getVideojuego(), videojuego)
            )
            .filter(evento ->
                contiene(evento.getCategoria(), categoria)
            )
            .filter(evento ->
                contiene(evento.getModalidad(), modalidad)
            )
            .filter(evento ->
                contiene(evento.getUbicacion(), ubicacion)
            )
            .filter(evento ->
                ocurreEnFecha(evento, fecha)
            )

            .sorted(Comparator.comparing(
                EventoResponseDTO::getFecha_inicio,
                Comparator.nullsLast(
                    Comparator.<LocalDateTime>reverseOrder()
                )
            ))

            .toList();

        // Enviar resultados y filtros a Thymeleaf
        model.addAttribute("eventos", eventos);

        model.addAttribute("nombre", nombre);
        model.addAttribute("videojuego", videojuego);
        model.addAttribute("categoria", categoria);
        model.addAttribute("modalidad", modalidad);
        model.addAttribute("ubicacion", ubicacion);
        model.addAttribute("fecha", fecha);

        model.addAttribute("publicidad", _publicidadService.obtenerPublicidadSeccion(PublicidadModel.SeccionPublicidad.EVENTOS));

        return "eventos";
    }


    // DETALLE DE EVENTO
    @GetMapping("/eventos/{id_evento}")
    public String detalleEvento(@PathVariable int id_evento,Model model) {

        EventoResponseDTO evento = _service.obtenerEventoId(id_evento);

        if (evento.getEstado() != EventoModel.EstadoEvento.ACTIVO) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"El evento no está disponible");
        }

        List<EventoMultimediaResponseDTO> multimedia = _service.obtenerMultimedia(id_evento);

        List<ComentarioEventoResponseDTO> comentarios = _service.obtenerComentariosEvento(id_evento);

        model.addAttribute("evento", evento);
        model.addAttribute("multimedia", multimedia);
        model.addAttribute("comentarios", comentarios);

        // Marcas que estaran presentes en el evento
        model.addAttribute("marcas", _publicidadService.obtenerMarcasEvento(id_evento));

        return "detalle-evento";
    }

    // FORMULARIO PARA REGISTRAR UN EVENTO (USUARIOS REGISTRADOS)
    @GetMapping("/eventos/nuevo")
    public String nuevoEvento(Model model) {
        model.addAttribute("evento", new EventoRequestDTO.Create());
        return VISTA_FORM_EVENTO;
    }

    @PostMapping("/eventos/nuevo")
    public String crearEvento(@Valid @ModelAttribute("evento") EventoRequestDTO.Create request, BindingResult result, Model model, Principal principal) {

        if (request.getFecha_inicio() == null) {
            result.rejectValue("fecha_inicio", "NotNull", "Debe indicar la fecha y hora de inicio");
        }

        if (request.getFecha_inicio() != null && request.getFecha_fin() != null
                && request.getFecha_fin().isBefore(request.getFecha_inicio())) {
            result.rejectValue("fecha_fin", "Fecha", "La fecha de término no puede ser anterior a la de inicio");
        }

        if (result.hasErrors()) {
            return VISTA_FORM_EVENTO;
        }

        try {
            EventoResponseDTO evento = _service.create(request, principal.getName());
            return REDIRECT_EVENTO + evento.getId_evento();
        } catch (RuntimeException e) {
            model.addAttribute("error", "No se pudo registrar el evento");
            return VISTA_FORM_EVENTO;
        }
    }

    // SUBIR MULTIMEDIA DEL EVENTO
    @PostMapping("/eventos/{id_evento}/multimedia")
    public String agregarMultimedia(@PathVariable int id_evento,@RequestParam("archivo") MultipartFile archivo) {
        _service.agregarMultimedia(id_evento, archivo);
        return REDIRECT_EVENTO + id_evento;
    }

    // AGREGAR COMENTARIO Y/O PUNTUACIÓN
    @PostMapping("/eventos/{id_evento}/comentarios")
    public String agregarComentario(@PathVariable int id_evento,@Valid @ModelAttribute ComentarioEventoRequestDTO request,Principal principal) {

        if (principal == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Debe iniciar sesión para comentar");
        }

        _service.agregarComentarioEvento(id_evento,request,principal.getName());

        return REDIRECT_EVENTO + id_evento;
    }

    // MODERACION DE COMENTARIOS (SOLO ADMIN)
    @GetMapping("/admin/comentarios")
    public String moderacionComentarios(Model model) {

        model.addAttribute("comentarios", _service.obtenerComentariosModeracion());

        return "moderacion-comentarios";
    }

    @PostMapping("/admin/comentarios/{id_comentario}/ocultar")
    public String ocultarComentario(@PathVariable int id_comentario) {
        _service.moderarComentario(id_comentario, ComentarioEventoModel.EstadoComentario.OCULTO);
        return REDIRECT_MODERACION;
    }

    @PostMapping("/admin/comentarios/{id_comentario}/publicar")
    public String publicarComentario(@PathVariable int id_comentario) {
        _service.moderarComentario(id_comentario, ComentarioEventoModel.EstadoComentario.VISIBLE);
        return REDIRECT_MODERACION;
    }

    // PAGINA DE LOGIN
    @GetMapping("/login")
    public String login() {
        return "login";
    }


    // METODO AUXILIAR PARA LOS FILTROS
    private boolean contiene(String valor, String filtro) {

        if (filtro == null || filtro.isBlank()) {
            return true;
        }

        if (valor == null) {
            return false;
        }

        return valor.toLowerCase(Locale.ROOT)
            .contains(filtro.trim().toLowerCase(Locale.ROOT));
    }

    // METODO AUXILIAR PARA EL FILTRO POR FECHA (el evento se realiza ese dia)
    private boolean ocurreEnFecha(EventoResponseDTO evento, LocalDate fecha) {

        if (fecha == null) {
            return true;
        }

        if (evento.getFecha_inicio() == null) {
            return false;
        }

        LocalDate inicio = evento.getFecha_inicio().toLocalDate();
        LocalDate fin = evento.getFecha_fin() != null ? evento.getFecha_fin().toLocalDate() : inicio;

        return !fecha.isBefore(inicio) && !fecha.isAfter(fin);
    }

}
