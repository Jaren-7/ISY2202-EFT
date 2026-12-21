package com.isy2202.duocplay.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    // LAS FOTOS, VIDEOS Y AVATARES SUBIDOS SE GUARDAN EN ESTA CARPETA,
    // SE SIRVEN DESDE EL DISCO PARA QUE SE VEAN SIN REINICIAR LA APLICACION
    private static final String RUTA_IMAGENES = "file:src/main/resources/static/img/";

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/img/**")
            .addResourceLocations(RUTA_IMAGENES, "classpath:/static/img/");
    }

}
