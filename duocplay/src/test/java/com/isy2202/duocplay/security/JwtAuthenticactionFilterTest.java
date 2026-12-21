package com.isy2202.duocplay.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import io.jsonwebtoken.JwtException;

@ExtendWith(MockitoExtension.class)
class JwtAuthenticactionFilterTest {

    @Mock
    private JwtService _jwtService;

    @Mock
    private UsuarioDetailsService _userDetailsService;

    private JwtAuthenticactionFilter _filter;

    private final UserDetails _usuario = User.withUsername("gamer").password("hash").roles("USUARIO").build();

    @BeforeEach
    void setUp() {
        _filter = new JwtAuthenticactionFilter(_jwtService, _userDetailsService);
        SecurityContextHolder.clearContext();
    }

    @AfterEach
    void limpiar() {
        SecurityContextHolder.clearContext();
    }

    private MockHttpServletRequest request(String authorization) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        if (authorization != null) {
            request.addHeader("Authorization", authorization);
        }
        return request;
    }

    @Test
    void sinHeaderOSinBearerContinuaSinAutenticar() throws Exception {
        MockFilterChain chain = new MockFilterChain();
        _filter.doFilter(request(null), new MockHttpServletResponse(), chain);
        assertNotNull(chain.getRequest());

        _filter.doFilter(request("Basic abc"), new MockHttpServletResponse(), new MockFilterChain());

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(_jwtService, never()).extractUsername(any());
    }

    @Test
    void tokenValidoAutenticaAlUsuario() throws Exception {
        when(_jwtService.extractUsername("token")).thenReturn("gamer");
        when(_userDetailsService.loadUserByUsername("gamer")).thenReturn(_usuario);
        when(_jwtService.isTokenValid("token", _usuario)).thenReturn(true);

        _filter.doFilter(request("Bearer token"), new MockHttpServletResponse(), new MockFilterChain());

        assertEquals("gamer", SecurityContextHolder.getContext().getAuthentication().getName());
    }

    @Test
    void tokenNoValidoNoAutentica() throws Exception {
        when(_jwtService.extractUsername("token")).thenReturn("gamer");
        when(_userDetailsService.loadUserByUsername("gamer")).thenReturn(_usuario);
        when(_jwtService.isTokenValid("token", _usuario)).thenReturn(false);

        _filter.doFilter(request("Bearer token"), new MockHttpServletResponse(), new MockFilterChain());

        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void tokenMalformadoOUsuarioInexistenteLimpiaElContexto() throws Exception {
        when(_jwtService.extractUsername("malo")).thenThrow(new JwtException("malformado"));
        _filter.doFilter(request("Bearer malo"), new MockHttpServletResponse(), new MockFilterChain());
        assertNull(SecurityContextHolder.getContext().getAuthentication());

        when(_jwtService.extractUsername("borrado")).thenReturn("borrado");
        when(_userDetailsService.loadUserByUsername("borrado")).thenThrow(new UsernameNotFoundException("no"));
        _filter.doFilter(request("Bearer borrado"), new MockHttpServletResponse(), new MockFilterChain());
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void siYaHayAutenticacionOUsernameNuloNoCargaUsuario() throws Exception {
        when(_jwtService.extractUsername("nulo")).thenReturn(null);
        _filter.doFilter(request("Bearer nulo"), new MockHttpServletResponse(), new MockFilterChain());

        SecurityContextHolder.getContext().setAuthentication(
            new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(_usuario, null, List.of()));
        when(_jwtService.extractUsername("token")).thenReturn("gamer");
        _filter.doFilter(request("Bearer token"), new MockHttpServletResponse(), new MockFilterChain());

        verify(_userDetailsService, never()).loadUserByUsername(any());
    }
}
