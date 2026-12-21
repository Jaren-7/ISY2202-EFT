package com.isy2202.duocplay.dto.request;

import com.isy2202.duocplay.model.PublicidadModel;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PublicidadRequestDTO {

    @NotBlank(message = "Debe ingresar la marca")
    @Size(max = 100, message = "La marca no puede superar los 100 caracteres")
    private String marca;

    @Size(max = 255, message = "La descripción no puede superar los 255 caracteres")
    private String descripcion;

    // Solo se aceptan enlaces http o https (evita enlaces javascript:)
    @Size(max = 300, message = "La URL no puede superar los 300 caracteres")
    @Pattern(regexp = "^(https?://.*)?$", message = "La URL debe comenzar con http:// o https://")
    private String url_sitio;

    @NotNull(message = "Debe indicar la sección donde se mostrará la publicidad")
    private PublicidadModel.SeccionPublicidad seccion;

    // Evento donde la marca estará presente (opcional)
    private Integer id_evento;
}
