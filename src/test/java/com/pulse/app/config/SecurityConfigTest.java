package com.pulse.app.config;



import com.pulse.app.controller.AuthController;
import com.pulse.app.controller.FeedController;
import com.pulse.app.dto.AuthDtos;
import com.pulse.app.service.AuthService;
import com.pulse.app.service.FeedService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {AuthController.class, FeedController.class})
@Import(SecurityConfig.class)
class SecurityConfigTest {

    @Autowired MockMvc mockMvc;
    @MockBean
    AuthService authService;
    @MockBean
    FeedService feedService;
    @MockBean
    JwtAuthFilter jwtAuthFilter;

    @Test
    void authRequestCode_isPublic() throws Exception {
        Mockito.doNothing().when(authService).requestCode(Mockito.any(AuthDtos.RequestCode.class));
        mockMvc.perform(post("/api/auth/request-code")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"channel\":\"email\",\"value\":\"a@b.c\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void feedNearby_requiresAuth() throws Exception {
        mockMvc.perform(get("/api/feed/nearby?lat=0&lon=0"))
                .andExpect(status().isUnauthorized());
    }
}