
package com.bank.bankapplication.config;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private static final String SECRET =
            "my-test-secret-key-must-be-at-least-32-characters";

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(SECRET, 3600000);
    }

    @Test
    @DisplayName("Should generate a valid JWT token")
    void generateToken_Success() {

        String token = jwtService.generateToken(
                "john@example.com",
                "ROLE_CUSTOMER"
        );

        assertNotNull(token);
        assertFalse(token.isBlank());
    }

    @Test
    @DisplayName("Should extract email from valid JWT")
    void extractEmail_Success() {

        String token = jwtService.generateToken(
                "john@example.com",
                "ROLE_CUSTOMER"
        );

        String email = jwtService.extractEmail(token);

        assertEquals("john@example.com", email);
    }

    @Test
    @DisplayName("Should extract role from valid JWT")
    void extractRole_Success() {

        String token = jwtService.generateToken(
                "john@example.com",
                "ROLE_CUSTOMER"
        );

        String role = jwtService.extractRole(token);

        assertEquals("ROLE_CUSTOMER", role);
    }

    @Test
    @DisplayName("Should validate a correctly signed and unexpired token")
    void isTokenValid_Success() {

        String token = jwtService.generateToken(
                "john@example.com",
                "ROLE_CUSTOMER"
        );

        boolean result = jwtService.isTokenValid(
                token,
                "john@example.com"
        );

        assertTrue(result);
    }

    @Test
    @DisplayName("Should reject token when email does not match")
    void isTokenValid_EmailMismatch() {

        String token = jwtService.generateToken(
                "john@example.com",
                "ROLE_CUSTOMER"
        );

        boolean result = jwtService.isTokenValid(
                token,
                "another@example.com"
        );

        assertFalse(result);
    }

    @Test
    @DisplayName("Should reject an expired JWT")
    void extractAllClaims_ExpiredToken() {

        SecretKey key = Keys.hmacShaKeyFor(
                SECRET.getBytes(StandardCharsets.UTF_8)
        );

        Date pastDate = new Date(System.currentTimeMillis() - 60000);

        String expiredToken = Jwts.builder()
                .subject("john@example.com")
                .claim("role", "ROLE_CUSTOMER")
                .issuedAt(pastDate)
                .expiration(pastDate)
                .signWith(key)
                .compact();

        assertThrows(
                JwtException.class,
                () -> jwtService.extractAllClaims(expiredToken)
        );
    }

    @Test
    @DisplayName("Should reject a token signed with a different secret")
    void extractAllClaims_InvalidSignature() {

        SecretKey differentKey = Keys.hmacShaKeyFor(
                "another-test-secret-key-must-be-at-least-32-characters"
                        .getBytes(StandardCharsets.UTF_8)
        );

        String token = Jwts.builder()
                .subject("john@example.com")
                .claim("role", "ROLE_CUSTOMER")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 3600000))
                .signWith(differentKey)
                .compact();

        assertThrows(
                JwtException.class,
                () -> jwtService.extractAllClaims(token)
        );
    }

    @Test
    @DisplayName("Should reject a malformed JWT")
    void extractAllClaims_MalformedToken() {

        assertThrows(
                JwtException.class,
                () -> jwtService.extractAllClaims("invalid.jwt.token")
        );
    }
}
