package com.pulse.app.config;


import com.pulse.app.service.JwtService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.junit.jupiter.api.Assertions.*;

public class JwtAuthFilterTest {

    @AfterEach
    void clear() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void validToken_setsAuthentication() throws Exception {
        JwtService jwt = new JwtService(
                "TEST_SECRET_32_BYTES_MIN_LEN_SECRET__", // >= 32 байт для HS256
                "issuer",
                60
        );
        String token = jwt.issue("42");
        JwtAuthFilter filter = new JwtAuthFilter(jwt);

        MockHttpServletRequest req = new MockHttpServletRequest();
        req.addHeader("Authorization", "Bearer " + token);
        MockHttpServletResponse res = new MockHttpServletResponse();

        // прогоняем фильтр; простая лямбда-цепочка
        filter.doFilter(req, res, (r, s) -> { /* no-op chain */ });

        var auth = SecurityContextHolder.getContext().getAuthentication();
        assertNotNull(auth, "Аутентификация должна быть установлена");
        assertEquals("42", auth.getPrincipal(), "В principal должен быть userId как String");
    }

    @Test
    void invalidToken_doesNotAuthenticate() throws Exception {
        JwtService jwt = new JwtService(
                "TEST_SECRET_32_BYTES_MIN_LEN_SECRET__", "issuer", 60
        );
        JwtAuthFilter filter = new JwtAuthFilter(jwt);

        MockHttpServletRequest req = new MockHttpServletRequest();
        req.addHeader("Authorization", "Bearer not-a-valid-token");
        MockHttpServletResponse res = new MockHttpServletResponse();

        filter.doFilter(req, res, (r, s) -> { /* no-op */ });

        assertNull(SecurityContextHolder.getContext().getAuthentication(),
                "При невалидном токене аутентификации быть не должно");
    }
}