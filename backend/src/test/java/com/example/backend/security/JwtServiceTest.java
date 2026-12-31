package com.example.backend.security;

import com.example.backend.user.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Base64;
import static org.junit.jupiter.api.Assertions.assertEquals;

class JwtServiceTest {
    private static final String SECRET_KEY = Base64.getEncoder().encodeToString(new byte[32]);
    private final JwtService jwtService = new JwtService();

    @BeforeEach
    void configureService() {
        ReflectionTestUtils.setField(jwtService, "secretKey", SECRET_KEY);
        ReflectionTestUtils.setField(jwtService, "accessTokenExpiration", 2_000L);
        ReflectionTestUtils.setField(jwtService, "refreshTokenExpiration", 8_000L);
    }

    @Test
    void tokensUseConfiguredExpirationsAndUserEmailAsSubject() {
        User user = new User();
        user.setEmail("maria@example.com");

        Claims accessClaims = parse(jwtService.generateToken(user));
        Claims refreshClaims = parse(jwtService.generateRefreshToken(user));

        assertEquals("maria@example.com", accessClaims.getSubject());
        assertEquals(2_000L, accessClaims.getExpiration().getTime() - accessClaims.getIssuedAt().getTime());
        assertEquals("maria@example.com", refreshClaims.getSubject());
        assertEquals(8_000L, refreshClaims.getExpiration().getTime() - refreshClaims.getIssuedAt().getTime());
    }

    private Claims parse(String token) {
        return Jwts.parser()
                .verifyWith(Keys.hmacShaKeyFor(Decoders.BASE64.decode(SECRET_KEY)))
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
