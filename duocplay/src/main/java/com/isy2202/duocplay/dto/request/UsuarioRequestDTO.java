package com.isy2202.duocplay.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

public class UsuarioRequestDTO {
    
    @Data 
    @NoArgsConstructor 
    @AllArgsConstructor 
    @Builder 
    public static class Create {

        @NotBlank(message = "El nombre no puede estar vacío")
        @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
        private String nombre;

        @NotBlank(message = "el nombre de usuario no puede estar vacío")
        @Pattern(regexp = "^[a-zA-Z0-9_]{3,50}$", message = "El nombre de usuario debe tener entre 3 y 50 caracteres (letras, números o _)")
        private String username;

        @NotBlank(message = "El email no puede estar vacío")
        @Email(message = "El email no tiene un formato válido")
        @Size(max = 150, message = "El email no puede superar los 150 caracteres")
        private String email;

        @NotBlank(message = "La contraseña no puede estar vacía")
        @Size(min = 8, max = 72, message = "La contraseña debe tener entre 8 y 72 caracteres")
        private String password;

        // Tipo de cuenta: USUARIO (gamer) o EMPRESA. Nunca ADMIN ni ORGANIZADOR
        @Pattern(regexp = "^(USUARIO|EMPRESA)?$", message = "El tipo de cuenta no es válido")
        private String tipo_cuenta;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Update {

        @NotNull(message = "Debe indicar el ID del usuario")
        private int id_usuario;

        @NotBlank(message = "El nombre no puede estar vacío")
        private String nombre;

        @NotBlank(message = "El email no puede estar vacío")
        @Email(message = "El email no tiene un formato válido")
        private String email;
    }

    // DATOS QUE EL USUARIO PUEDE EDITAR EN SU PERFIL
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Perfil {

        @NotBlank(message = "El nombre no puede estar vacío")
        @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
        private String nombre;

        @NotBlank(message = "El email no puede estar vacío")
        @Email(message = "El email no tiene un formato válido")
        @Size(max = 150, message = "El email no puede superar los 150 caracteres")
        private String email;

        @Size(max = 300, message = "Los juegos de interés no pueden superar los 300 caracteres")
        private String juegos_interes;

        private boolean notificar_eventos;

        private boolean notificar_promociones;
    }
}
