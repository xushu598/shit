package com.chuzhou.ich.common;

import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class JwtUtilsTest {

    private JwtUtils newJwtUtils() {
        JwtUtils jwtUtils = new JwtUtils();
        ReflectionTestUtils.setField(jwtUtils, "secret",
                "test-secret-key-test-secret-key-1234567890");
        ReflectionTestUtils.setField(jwtUtils, "expireHours", 1L);
        return jwtUtils;
    }

    @Test
    void tokenRoundTripPreservesClaims() {
        JwtUtils jwtUtils = newJwtUtils();
        String token = jwtUtils.createToken(42L, "admin", "admin");

        Claims claims = jwtUtils.parseToken(token);

        assertNotNull(claims);
        assertEquals(42L, claims.get("userId", Long.class));
        assertEquals("admin", claims.get("username", String.class));
        assertEquals("admin", claims.get("role", String.class));
    }

    @Test
    void invalidTokenReturnsNull() {
        JwtUtils jwtUtils = newJwtUtils();
        assertNull(jwtUtils.parseToken("not-a-valid-token"));
    }
}
