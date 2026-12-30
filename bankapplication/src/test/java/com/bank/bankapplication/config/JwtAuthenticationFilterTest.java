
package com.bank.bankapplication.config;

import io.jsonwebtoken.MalformedJwtException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import jakarta.servlet.FilterChain;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JwtAuthenticationFilterTest {

    private JwtService jwtService;
    private JwtAuthenticationFilter jwtAuthenticationFilter;
    private FilterChain filterChain;

    private MockHttpServletRequest request;
    private MockHttpServletResponse response;

    @BeforeEach
    void setUp() {
        jwtService = mock(JwtService.class);

        jwtAuthenticationFilter =
                new JwtAuthenticationFilter(jwtService);

        filterChain = mock(FilterChain.class);

        request = new MockHttpServletRequest();
        response = new MockHttpServletResponse();

        SecurityContextHolder.clearContext();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("Should authenticate customer with valid JWT")
    void doFilter_ValidToken() throws Exception {

        request.addHeader(
                "Authorization",
                "Bearer valid-token"
        );

        when(jwtService.extractEmail("valid-token"))
                .thenReturn("john@example.com");

        when(jwtService.isTokenValid(
                "valid-token",
                "john@example.com"
        )).thenReturn(true);

        when(jwtService.extractRole("valid-token"))
                .thenReturn("ROLE_CUSTOMER");

        jwtAuthenticationFilter.doFilter(
                request,
                response,
                filterChain
        );

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        assertNotNull(authentication);
        assertEquals("john@example.com", authentication.getName());
        assertTrue(authentication.isAuthenticated());

        assertTrue(authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_CUSTOMER")));

        verify(filterChain).doFilter(request, response);
    }

    @Test
    @DisplayName("Should continue without authentication when token is missing")
    void doFilter_MissingToken() throws Exception {

        jwtAuthenticationFilter.doFilter(
                request,
                response,
                filterChain
        );

        assertNull(
                SecurityContextHolder.getContext().getAuthentication()
        );

        verifyNoInteractions(jwtService);
        verify(filterChain).doFilter(request, response);
    }

    @Test
    @DisplayName("Should reject malformed JWT")
    void doFilter_MalformedToken() throws Exception {

        request.addHeader(
                "Authorization",
                "Bearer invalid-token"
        );

        when(jwtService.extractEmail("invalid-token"))
                .thenThrow(new MalformedJwtException("Invalid JWT"));

        jwtAuthenticationFilter.doFilter(
                request,
                response,
                filterChain
        );

        assertNull(
                SecurityContextHolder.getContext().getAuthentication()
        );

        verify(filterChain).doFilter(request, response);
    }

    @Test
    @DisplayName("Should not authenticate an expired or invalid token")
    void doFilter_InvalidToken() throws Exception {

        request.addHeader(
                "Authorization",
                "Bearer expired-token"
        );

        when(jwtService.extractEmail("expired-token"))
                .thenReturn("john@example.com");

        when(jwtService.isTokenValid(
                "expired-token",
                "john@example.com"
        )).thenReturn(false);

        jwtAuthenticationFilter.doFilter(
                request,
                response,
                filterChain
        );

        assertNull(
                SecurityContextHolder.getContext().getAuthentication()
        );

        verify(jwtService, never()).extractRole("expired-token");
        verify(filterChain).doFilter(request, response);
    }

    @Test
    @DisplayName("Should ignore Authorization header without Bearer prefix")
    void doFilter_InvalidAuthorizationHeader() throws Exception {

        request.addHeader(
                "Authorization",
                "Basic some-token"
        );

        jwtAuthenticationFilter.doFilter(
                request,
                response,
                filterChain
        );

        assertNull(
                SecurityContextHolder.getContext().getAuthentication()
        );

        verifyNoInteractions(jwtService);
        verify(filterChain).doFilter(request, response);
    }

    @Test
    @DisplayName("Should not authenticate when JWT email is null")
    void doFilter_NullEmail() throws Exception {

        request.addHeader("Authorization", "Bearer valid-token");

        when(jwtService.extractEmail("valid-token"))
                .thenReturn(null);

        jwtAuthenticationFilter.doFilter(request, response, filterChain);

        assertNull(
                SecurityContextHolder.getContext().getAuthentication()
        );

        verify(jwtService, never()).isTokenValid(anyString(), anyString());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    @DisplayName("Should not overwrite existing authentication")
    void doFilter_ExistingAuthentication() throws Exception {

        request.addHeader("Authorization", "Bearer valid-token");

        var existingAuthentication =
                new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                        "existing@example.com",
                        null,
                        java.util.List.of(
                                new org.springframework.security.core.authority.SimpleGrantedAuthority(
                                        "ROLE_ADMIN"
                                )
                        )
                );

        SecurityContextHolder.getContext()
                .setAuthentication(existingAuthentication);

        when(jwtService.extractEmail("valid-token"))
                .thenReturn("john@example.com");

        jwtAuthenticationFilter.doFilter(request, response, filterChain);

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        assertNotNull(authentication);
        assertEquals("existing@example.com", authentication.getName());
        assertEquals("ROLE_ADMIN",
                authentication.getAuthorities().iterator().next().getAuthority());

        verify(jwtService, never()).isTokenValid(anyString(), anyString());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    @DisplayName("Should clear security context when IllegalArgumentException occurs")
    void doFilter_IllegalArgumentException() throws Exception {

        request.addHeader("Authorization", "Bearer invalid-token");

        SecurityContextHolder.getContext().setAuthentication(
                new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                        "existing@example.com",
                        null,
                        java.util.List.of(
                                new org.springframework.security.core.authority.SimpleGrantedAuthority(
                                        "ROLE_ADMIN"
                                )
                        )
                )
        );

        when(jwtService.extractEmail("invalid-token"))
                .thenThrow(new IllegalArgumentException("Invalid token argument"));

        jwtAuthenticationFilter.doFilter(request, response, filterChain);

        assertNull(
                SecurityContextHolder.getContext().getAuthentication()
        );

        verify(filterChain).doFilter(request, response);
    }
}
