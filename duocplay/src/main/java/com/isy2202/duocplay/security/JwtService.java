package com.isy2202.duocplay.security;

import java.util.Date;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

    // TIPOS DE TOKEN: el access token se usa en cada peticion y el refresh token solo para renovar
    private static final String CLAIM_TIPO = "tipo";
    private static final String TIPO_ACCESS = "access";
    private static final String TIPO_REFRESH = "refresh";

    private final SecretKey _secretKey;
    private final long _expiracionAccessMs;
    private final long _expiracionRefreshMs;

    // Refresh tokens ya usados (rotacion): si se intenta reutilizar uno, se rechaza
    private final Map<String, Date> _refreshUsados = new ConcurrentHashMap<>();

    public JwtService(
            @Value("${duocplay.jwt.secret}") String secret,
            @Value("${duocplay.jwt.expiracion-minutos:30}") long expiracionMinutos,
            @Value("${duocplay.jwt.refresh-expiracion-horas:24}") long refreshExpiracionHoras) {

        byte[] keyBytes = Decoders.BASE64.decode(secret);

        _secretKey = Keys.hmacShaKeyFor(keyBytes);
        _expiracionAccessMs = expiracionMinutos * 60 * 1000;
        _expiracionRefreshMs = refreshExpiracionHoras * 60 * 60 * 1000;
    }

    public String generateToken(UserDetails userDetails) {
        return construirToken(userDetails, TIPO_ACCESS, _expiracionAccessMs);
    }

    public String generateRefreshToken(UserDetails userDetails) {
        return construirToken(userDetails, TIPO_REFRESH, _expiracionRefreshMs);
    }

    // Duracion del access token en segundos (se informa al cliente)
    public long getExpiracionSegundos() {
        return _expiracionAccessMs / 1000;
    }

    private String construirToken(UserDetails userDetails, String tipo, long duracionMs) {

        Date ahora = new Date();

        return Jwts.builder()
        .id(UUID.randomUUID().toString())
        .subject(userDetails.getUsername())
        .claim(CLAIM_TIPO, tipo)
        .issuedAt(ahora)
        .expiration(new Date(ahora.getTime() + duracionMs))
        .signWith(_secretKey, Jwts.SIG.HS256)
        .compact();
    }

    public String extractUsername(String token) {

        return extractAllClaims(token).getSubject();
    }

    // Valida un access token (firma, expiracion, usuario y tipo)
    public boolean isTokenValid(String token, UserDetails userDetails) {
        try {
            Claims claims = extractAllClaims(token);

            return esValido(claims, userDetails) && TIPO_ACCESS.equals(claims.get(CLAIM_TIPO, String.class));
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    // Valida un refresh token y lo marca como usado para que no se pueda volver a ocupar
    public boolean usarRefreshToken(String token, UserDetails userDetails) {
        try {
            Claims claims = extractAllClaims(token);

            if (!esValido(claims, userDetails) || !TIPO_REFRESH.equals(claims.get(CLAIM_TIPO, String.class))) {
                return false;
            }

            limpiarRefreshExpirados();

            // putIfAbsent retorna null solo la primera vez que se usa el token
            return claims.getId() != null && _refreshUsados.putIfAbsent(claims.getId(), claims.getExpiration()) == null;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    private boolean esValido(Claims claims, UserDetails userDetails) {
        return claims.getSubject().equals(userDetails.getUsername()) && userDetails.isEnabled();
    }

    private void limpiarRefreshExpirados() {
        Date ahora = new Date();
        _refreshUsados.values().removeIf(expiracion -> expiracion.before(ahora));
    }

    private Claims extractAllClaims(String token) {

        return Jwts.parser()
            .verifyWith(_secretKey)
            .build()
            .parseSignedClaims(token)
            .getPayload();
    }
}
