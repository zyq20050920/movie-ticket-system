package com.movieticket.security;

import com.movieticket.user.Role;
import com.movieticket.user.User;
import com.movieticket.user.UserStatus;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtServiceTest {

    private final JwtService jwtService = new JwtService(
            Base64.getEncoder().encodeToString(
                    "0123456789abcdef0123456789abcdef".getBytes(StandardCharsets.UTF_8)
            ),
            60_000L
    );

    @Test
    void generatesAndValidatesToken() {
        User user = new User("alice", "Alice", "hash", Role.USER, UserStatus.ACTIVE);
        ReflectionTestUtils.setField(user, "id", 42L);

        String token = jwtService.generateToken(user);

        assertEquals(3, token.split("\\.").length);
        assertEquals("alice", jwtService.extractUsername(token));

        UserDetails alice = org.springframework.security.core.userdetails.User.withUsername("alice")
                .password("hash")
                .roles("USER")
                .build();
        UserDetails bob = org.springframework.security.core.userdetails.User.withUsername("bob")
                .password("hash")
                .roles("USER")
                .build();

        assertTrue(jwtService.isTokenValid(token, alice));
        assertFalse(jwtService.isTokenValid(token, bob));
    }

    @Test
    void rejectsInvalidSecret() {
        assertThrows(IllegalStateException.class, () -> new JwtService("not-base64!", 60_000L));
        assertThrows(IllegalStateException.class, () -> new JwtService(
                Base64.getEncoder().encodeToString("short".getBytes(StandardCharsets.UTF_8)),
                60_000L
        ));
    }
}
