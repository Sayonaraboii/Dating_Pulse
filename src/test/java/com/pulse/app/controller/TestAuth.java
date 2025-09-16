package com.pulse.app.controller;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.util.Collections;

public class TestAuth {
    public static Authentication authWithUserId(long id) {
        // principal = "id" — именно такую строку ждёт твой контроллер
        return new UsernamePasswordAuthenticationToken(String.valueOf(id), null, Collections.emptyList());
    }
}
