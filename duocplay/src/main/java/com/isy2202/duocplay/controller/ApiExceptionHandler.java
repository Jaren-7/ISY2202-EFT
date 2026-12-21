package com.isy2202.duocplay.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = {
    EventoController.class,
    UsuarioController.class,
    ModeracionController.class
})
public class ApiExceptionHandler {

    // LAS REGLAS DE NEGOCIO DE LOS SERVICIOS LANZAN RuntimeException CON UN MENSAJE PARA EL USUARIO,
    // SE RESPONDEN COMO 400 EN VEZ DE 500. CUALQUIER OTRO ERROR (BASE DE DATOS, ETC.) SIGUE SU CURSO
    // NORMAL Y SE RESPONDE SIN DETALLES PARA NO EXPONER INFORMACION INTERNA
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, String>> manejarReglaDeNegocio(RuntimeException e) {

        if (e.getClass() != RuntimeException.class) {
            throw e;
        }

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage()));
    }

}
