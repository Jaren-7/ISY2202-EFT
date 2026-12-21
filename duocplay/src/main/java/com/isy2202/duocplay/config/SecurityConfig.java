package com.isy2202.duocplay.config;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;

import com.isy2202.duocplay.security.JwtAuthenticactionFilter;
import com.isy2202.duocplay.security.UsuarioDetailsService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.Locale;
import java.util.Set;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.http.SessionCreationPolicy;
import jakarta.servlet.DispatcherType;


@Configuration 
public class SecurityConfig {

    private static final String CSP_POLICY =
    "default-src 'self'; " +
    "base-uri 'self'; " +
    "form-action 'self'; " +
    "frame-ancestors 'self'; " +
    "object-src 'none'; " +
    "img-src 'self' data:; " +
    "style-src 'self'; " +
    "script-src 'self'; " +
    "font-src 'self'; " +
    "connect-src 'self'";
    
    private static final Set<String> METODOS_SEGUROS = Set.of("GET", "HEAD", "OPTIONS", "TRACE");

    // CSRF EN LA API: se exige el token CSRF a las peticiones que modifican datos, salvo que
    // usen JWT en la cabecera Authorization o envien JSON. Otro sitio no puede agregar esa cabecera
    // ni enviar JSON desde el navegador sin permiso CORS, por lo que esas peticiones no se pueden falsificar
    static boolean requiereCsrfEnApi(HttpServletRequest request) {

        if (METODOS_SEGUROS.contains(request.getMethod())) {
            return false;
        }

        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);

        if (authorization != null && authorization.startsWith("Bearer ")) {
            return false;
        }

        String contentType = request.getContentType();

        return contentType == null
            || !contentType.toLowerCase(Locale.ROOT).startsWith(MediaType.APPLICATION_JSON_VALUE);
    }
    
    @Bean 
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider(
            UsuarioDetailsService userDetailsService,
            PasswordEncoder passwordEncoder) {

        DaoAuthenticationProvider provider =
            new DaoAuthenticationProvider(userDetailsService);

        provider.setPasswordEncoder(passwordEncoder);

        return provider;
    }


    // EXPONER AUTHENTICATION MANAGER
    @Bean
    public AuthenticationManager authenticationManager(
            DaoAuthenticationProvider authenticationProvider) {

        return new ProviderManager(authenticationProvider);
    }


    // EVITAR REGISTRO AUTOMATICO DEL FILTRO JWT
    @Bean
    public FilterRegistrationBean<JwtAuthenticactionFilter> jwtFilterRegistration(
            JwtAuthenticactionFilter filter) {

        FilterRegistrationBean<JwtAuthenticactionFilter> registration =
            new FilterRegistrationBean<>(filter);

        registration.setEnabled(false);

        return registration;
    }


    // SEGURIDAD PARA API REST CON JWT
    @Bean
    @Order(1)
    public SecurityFilterChain apiSecurityFilterChain(
            org.springframework.security.config.annotation.web.builders.HttpSecurity http,
            JwtAuthenticactionFilter jwtFilter,
            DaoAuthenticationProvider authenticationProvider) throws Exception {

        http
            .securityMatcher("/api/**")

            // API sin sesiones y con autenticacion JWT.
            // CSRF se mantiene activo para las peticiones que podrian enviarse desde otro sitio
            .csrf(csrf -> csrf
                .requireCsrfProtectionMatcher(SecurityConfig::requiereCsrfEnApi)
            )

            .headers(headers -> headers
               .contentSecurityPolicy(csp -> csp
                  .policyDirectives(CSP_POLICY)
                )
               .referrerPolicy(referrer -> referrer
                  .policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN)
                )
            )

            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            .authenticationProvider(authenticationProvider)

            // PERMISOS DE LOS ENDPOINTS
            .authorizeHttpRequests(auth -> auth

                // Registro publico
                .requestMatchers(HttpMethod.POST, "/api/usuarios").permitAll()

                // Login y renovacion de token publicos
                .requestMatchers(HttpMethod.POST, "/api/auth/login", "/api/auth/refresh").permitAll()

                // Consulta publica de eventos
                .requestMatchers(HttpMethod.GET, "/api/eventos", "/api/eventos/**").permitAll()

                // Crear eventos: solo usuarios registrados
                .requestMatchers(HttpMethod.POST, "/api/eventos")
                    .authenticated()

                // Comentar y puntuar eventos: usuarios autenticados
                .requestMatchers(HttpMethod.POST, "/api/eventos/*/comentarios")
                    .authenticated()

                // Actualizar eventos: temporalmente solo ADMIN
                .requestMatchers(HttpMethod.PUT, "/api/eventos")
                    .hasRole("ADMIN")

                // Desactivar eventos: temporalmente solo ADMIN
                .requestMatchers(HttpMethod.DELETE, "/api/eventos/**")
                    .hasRole("ADMIN")

                // Administracion de usuarios: ADMIN
                .requestMatchers("/api/usuarios", "/api/usuarios/**")
                    .hasRole("ADMIN")

                // Moderacion de comentarios: ADMIN
                .requestMatchers("/api/moderacion/**")
                    .hasRole("ADMIN")

                // Cualquier otro endpoint requiere autenticacion
                .anyRequest().authenticated()
            )

            // Respuestas HTTP para errores de seguridad
            .exceptionHandling(exception -> exception

                .authenticationEntryPoint((request, response, authException) ->
                    response.sendError(HttpServletResponse.SC_UNAUTHORIZED)
                )

                .accessDeniedHandler((request, response, accessDeniedException) ->
                    response.sendError(HttpServletResponse.SC_FORBIDDEN)
                )
            )

            // Incorporar filtro JWT
            .addFilterBefore(
                jwtFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }


    // SEGURIDAD PARA PAGINAS THYMELEAF
    @Bean
    @Order(2)
    public SecurityFilterChain webSecurityFilterChain(
            org.springframework.security.config.annotation.web.builders.HttpSecurity http,
            DaoAuthenticationProvider authenticationProvider) throws Exception {

        http

            .headers(headers -> headers
                    .contentSecurityPolicy(csp -> csp
                        .policyDirectives(CSP_POLICY)
                    )
                    .referrerPolicy(referrer -> referrer
                        .policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN)
                    )
            )

            .authenticationProvider(authenticationProvider)

            .authorizeHttpRequests(auth -> auth

                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()

                // Paginas y recursos publicos
                .requestMatchers(
                    "/",
                    "/login",
                    "/registro",
                    "/eventos",
                    "/css/**",
                    "/js/**",
                    "/img/**",
                    "/images/**",
                    "/webjars/**",
                    "/favicon.ico"
                ).permitAll()

                // Paginas de administracion: solo ADMIN
                .requestMatchers("/admin/**").hasRole("ADMIN")

                // Gestion de marcas y publicidad: solo EMPRESA
                .requestMatchers("/empresa/**").hasRole("EMPRESA")

                // Resto de las paginas requieren autenticacion
                .anyRequest().authenticated()
            )

            // Login mediante formulario para Thymeleaf
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/", true)
                .failureUrl("/login?error")
                .permitAll()
            )

            // Cierre de sesion
            .logout(Customizer.withDefaults());

        return http.build();
    }

}
