package com.isy2202.duocplay.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;

class JwtServiceTest {

    private static final String SECRET = "bupCY5fXvbviWRbTTlwojGr9mkC+R8U5rZIH5NrYXwRDJFuuO7Byl7OI9o7YoSHO";
    private static final String OTRO_SECRET = "c2VjcmV0by1kaXN0aW50by1wYXJhLXBydWViYXMtZGUtZmlybWEtand0LTEyMzQ1Njc4OTA=";

    private final JwtService _jwtService = new JwtService(SECRET, 30, 24);

    private UserDetails usuario(String username, boolean activo) {
        return User.withUsername(username).password("hash").authorities(List.of()).disabled(!activo).build();
    }

    @Test
    void generaTokenYExtraeUsername() {
        String token = _jwtService.generateToken(usuario("gamer", true));

        assertEquals("gamer", _jwtService.extractUsername(token));
        assertTrue(_jwtService.isTokenValid(token, usuario("gamer", true)));
    }

    @Test
    void tokenNoValidoParaOtroUsuarioOUsuarioInactivo() {
        String token = _jwtService.generateToken(usuario("gamer", true));

        assertFalse(_jwtService.isTokenValid(token, usuario("otro", true)));
        assertFalse(_jwtService.isTokenValid(token, usuario("gamer", false)));
    }

    @Test
    void tokenFirmadoConOtraClaveOAlteradoEsRechazado() {
        String tokenAjeno = new JwtService(OTRO_SECRET, 30, 24).generateToken(usuario("gamer", true));

        assertFalse(_jwtService.isTokenValid(tokenAjeno, usuario("gamer", true)));
        assertFalse(_jwtService.isTokenValid("token.invalido.123", usuario("gamer", true)));
        assertThrows(JwtException.class, () -> _jwtService.extractUsername(tokenAjeno));
    }

    @Test
    void tokenIncluyeExpiracionYUnTokenExpiradoEsRechazado() {
        assertEquals(1800, _jwtService.getExpiracionSegundos());

        // Servicio con duracion negativa: el token se genera ya expirado
        JwtService servicioExpirado = new JwtService(SECRET, -1, -1);
        String token = servicioExpirado.generateToken(usuario("gamer", true));

        assertFalse(servicioExpirado.isTokenValid(token, usuario("gamer", true)));
        assertThrows(ExpiredJwtException.class, () -> servicioExpirado.extractUsername(token));
    }

    @Test
    void refreshTokenNoSirveComoAccessTokenNiAlReves() {
        String access = _jwtService.generateToken(usuario("gamer", true));
        String refresh = _jwtService.generateRefreshToken(usuario("gamer", true));

        assertFalse(_jwtService.isTokenValid(refresh, usuario("gamer", true)));
        assertFalse(_jwtService.usarRefreshToken(access, usuario("gamer", true)));
    }

    @Test
    void refreshTokenSoloSePuedeUsarUnaVez() {
        String refresh = _jwtService.generateRefreshToken(usuario("gamer", true));

        assertTrue(_jwtService.usarRefreshToken(refresh, usuario("gamer", true)));

        // Reutilizar el mismo refresh token (posible robo) es rechazado
        assertFalse(_jwtService.usarRefreshToken(refresh, usuario("gamer", true)));
    }

    @Test
    void refreshTokenInvalidoDeOtroUsuarioOAlteradoEsRechazado() {
        String refresh = _jwtService.generateRefreshToken(usuario("gamer", true));

        assertFalse(_jwtService.usarRefreshToken(refresh, usuario("otro", true)));
        assertFalse(_jwtService.usarRefreshToken(refresh, usuario("gamer", false)));
        assertFalse(_jwtService.usarRefreshToken("token.invalido.123", usuario("gamer", true)));
    }
}
