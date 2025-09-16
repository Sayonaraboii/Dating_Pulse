package com.pulse.app.config;


import com.pulse.app.service.JwtService;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class JwtServiceTest {

    @Test
    void issueAndParse_ok() {
        JwtService jwt = new JwtService(
                "TEST_SECRET_32_BYTES_MIN_LEN_SECRET__",
                "pulse-app-test",
                60
        );

        String token = jwt.issue("123");
        assertNotNull(token);

        Claims claims = jwt.parse(token);
        assertEquals("123", claims.getSubject());
        assertEquals("pulse-app-test", claims.getIssuer());
        assertNotNull(claims.getExpiration());
    }
}