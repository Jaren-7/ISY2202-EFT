package com.isy2202.duocplay.config;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;

class WebConfigTest {

    @Test
    void registraLasImagenesDesdeElDiscoYElClasspath() {
        ResourceHandlerRegistry registry = mock(ResourceHandlerRegistry.class);
        ResourceHandlerRegistration registro = mock(ResourceHandlerRegistration.class);
        when(registry.addResourceHandler(anyString())).thenReturn(registro);

        new WebConfig().addResourceHandlers(registry);

        verify(registry).addResourceHandler("/img/**");
        verify(registro).addResourceLocations("file:src/main/resources/static/img/", "classpath:/static/img/");
    }

}
