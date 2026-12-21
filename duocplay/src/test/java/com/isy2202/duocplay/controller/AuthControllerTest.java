package com.isy2202.duocplay.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.server.ResponseStatusException;

import com.isy2202.duocplay.dto.request.AuthRequestDTO;
import com.isy2202.duocplay.dto.response.AuthResponseDTO;
import com.isy2202.duocplay.dto.request.RefreshTokenRequestDTO;
import com.isy2202.duocplay.security.JwtService;
import com.isy2202.duocplay.security.UsuarioDetailsService;

import io.jsonwebtoken.JwtException;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthenticationManager _authManager;

    @Mock
    private JwtService _jwtService;

    @Mock
    private UsuarioDetailsService _userDetailsService;

    @InjectMocks
    private AuthController _controller;

    @Test
    void loginCorrectoRetornaTokenBearerYRol() {
        UserDetails usuario = new User("admin", "hash", List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));

        when(_authManager.authenticate(any()))
            .thenReturn(new UsernamePasswordAuthenticationToken(usuario, null, usuario.getAuthorities()));
        when(_jwtService.generateToken(usuario)).thenReturn("token-jwt");
        when(_jwtService.generateRefreshToken(usuario)).thenReturn("refresh-jwt");
        when(_jwtService.getExpiracionSegundos()).thenReturn(1800L);

        ResponseEntity<AuthResponseDTO> response = _controller.login(new AuthRequestDTO("admin", "Admin123"));

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("token-jwt", response.getBody().getAccessToken());
        assertEquals("refresh-jwt", response.getBody().getRefreshToken());
        assertEquals(1800L, response.getBody().getExpiresIn());
        assertEquals("Bearer", response.getBody().getTokenType());
        assertEquals("ADMIN", response.getBody().getRol());
    }

    @Test
    void loginIncorrectoRetorna401SinIndicarQueDatoFallo() {
        when(_authManager.authenticate(any())).thenThrow(new BadCredentialsException("bad"));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
            () -> _controller.login(new AuthRequestDTO("admin", "mala")));

        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
    }

    // ===== RENOVACION DE TOKEN =====

    @Test
    void refreshValidoEntregaNuevosTokens() {
        UserDetails usuario = new User("gamer", "hash", List.of(new SimpleGrantedAuthority("ROLE_USUARIO")));

        when(_jwtService.extractUsername("refresh-viejo")).thenReturn("gamer");
        when(_userDetailsService.loadUserByUsername("gamer")).thenReturn(usuario);
        when(_jwtService.usarRefreshToken("refresh-viejo", usuario)).thenReturn(true);
        when(_jwtService.generateToken(usuario)).thenReturn("access-nuevo");
        when(_jwtService.generateRefreshToken(usuario)).thenReturn("refresh-nuevo");

        ResponseEntity<AuthResponseDTO> response = _controller.refresh(new RefreshTokenRequestDTO("refresh-viejo"));

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("access-nuevo", response.getBody().getAccessToken());
        assertEquals("refresh-nuevo", response.getBody().getRefreshToken());
        assertEquals("USUARIO", response.getBody().getRol());
    }

    @Test
    void refreshReutilizadoOInvalidoRetorna401() {
        UserDetails usuario = new User("gamer", "hash", List.of(new SimpleGrantedAuthority("ROLE_USUARIO")));

        when(_jwtService.extractUsername("refresh-usado")).thenReturn("gamer");
        when(_userDetailsService.loadUserByUsername("gamer")).thenReturn(usuario);
        when(_jwtService.usarRefreshToken("refresh-usado", usuario)).thenReturn(false);
        when(_jwtService.extractUsername("refresh-falso")).thenThrow(new JwtException("firma invalida"));

        ResponseStatusException usado = assertThrows(ResponseStatusException.class,
            () -> _controller.refresh(new RefreshTokenRequestDTO("refresh-usado")));
        ResponseStatusException falso = assertThrows(ResponseStatusException.class,
            () -> _controller.refresh(new RefreshTokenRequestDTO("refresh-falso")));

        assertEquals(HttpStatus.UNAUTHORIZED, usado.getStatusCode());
        assertEquals(HttpStatus.UNAUTHORIZED, falso.getStatusCode());
    }
}
