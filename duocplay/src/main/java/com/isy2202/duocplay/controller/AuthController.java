package com.isy2202.duocplay.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.isy2202.duocplay.dto.request.AuthRequestDTO;
import com.isy2202.duocplay.dto.request.RefreshTokenRequestDTO;
import com.isy2202.duocplay.dto.response.AuthResponseDTO;
import com.isy2202.duocplay.security.JwtService;
import com.isy2202.duocplay.security.UsuarioDetailsService;

import io.jsonwebtoken.JwtException;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager _authManager;
    private final JwtService _jwtService;
    private final UsuarioDetailsService _userDetailsService;

    public AuthController(AuthenticationManager authenticationManager, JwtService jwtService, UsuarioDetailsService userDetailsService) {
        _authManager = authenticationManager;
        _jwtService = jwtService;
        _userDetailsService = userDetailsService;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody AuthRequestDTO request) {
        try {
            Authentication authentication = _authManager.authenticate(new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));

            UserDetails userDetails = (UserDetails) authentication.getPrincipal();

            return ResponseEntity.ok(generarRespuesta(userDetails));
        } catch (AuthenticationException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Usuario o contraseñas incorrectos");
        }

    }

    // RENOVACION DEL ACCESS TOKEN CON EL REFRESH TOKEN (cada refresh token se puede usar una sola vez)
    @PostMapping("/refresh")
    public ResponseEntity<AuthResponseDTO> refresh(@Valid @RequestBody RefreshTokenRequestDTO request) {
        try {
            String username = _jwtService.extractUsername(request.getRefreshToken());

            UserDetails userDetails = _userDetailsService.loadUserByUsername(username);

            if (!_jwtService.usarRefreshToken(request.getRefreshToken(), userDetails)) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token no válido");
            }

            return ResponseEntity.ok(generarRespuesta(userDetails));
        } catch (JwtException | IllegalArgumentException | UsernameNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token no válido");
        }
    }

    private AuthResponseDTO generarRespuesta(UserDetails userDetails) {

        String rol = userDetails.getAuthorities()
            .iterator()
            .next()
            .getAuthority()
            .replaceFirst("^ROLE_", "");

        return AuthResponseDTO.builder()
            .accessToken(_jwtService.generateToken(userDetails))
            .refreshToken(_jwtService.generateRefreshToken(userDetails))
            .tokenType("Bearer")
            .expiresIn(_jwtService.getExpiracionSegundos())
            .username(userDetails.getUsername())
            .rol(rol)
            .build();
    }

}
