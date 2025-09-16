package com.pulse.app.controller;


import com.pulse.app.config.SecurityConfig;
import com.pulse.app.dto.AuthDtos;
import com.pulse.app.service.AuthService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.notNullValue;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AuthController.class)
@Import(SecurityConfig.class)
class AuthControllerTest {

    @Autowired MockMvc mvc;
    @MockBean
    AuthService authService;
    // JwtAuthFilter не нужен для публичных эндпоинтов

    @Test
    void requestCode_ok() throws Exception {
        mvc.perform(post("/api/auth/request-code")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"channel\":\"email\",\"value\":\"a@b.c\"}"))
                .andExpect(status().isOk());

        ArgumentCaptor<AuthDtos.RequestCode> cap = ArgumentCaptor.forClass(AuthDtos.RequestCode.class);
        verify(authService).requestCode(cap.capture());
    }

    @Test
    void verify_returnsToken() throws Exception {
        when(authService.verifyAndIssue(any(AuthDtos.VerifyCode.class))).thenReturn("JWT123");

        mvc.perform(post("/api/auth/verify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"channel\":\"email\",\"value\":\"a@b.c\",\"code\":\"123456\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token", notNullValue()));

        verify(authService).verifyAndIssue(any(AuthDtos.VerifyCode.class));
    }
}