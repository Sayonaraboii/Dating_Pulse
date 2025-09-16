package com.pulse.app.controller;


import com.pulse.app.config.SecurityConfig;
import com.pulse.app.entity.MatchEntity;
import com.pulse.app.service.MatchService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = MatchController.class)
@Import(SecurityConfig.class)
class MatchControllerTest {

    @Autowired MockMvc mvc;
    @MockBean
    MatchService matchService;

    @Test
    void like_returnsMatchOrNull() throws Exception {
        MatchEntity m = new MatchEntity();
        // проставим пользователям, ID матчей БД выставляет — нам не критично для JSON сравнения
        m.setUserA(1L); m.setUserB(2L);

        when(matchService.like(eq(1L), eq(2L))).thenReturn(m);

        mvc.perform(post("/api/match/like")
                        .with(authentication(TestAuth.authWithUserId(1L)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"targetUserId\":2}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userA", is(1)))
                .andExpect(jsonPath("$.userB", is(2)));
    }

    @Test
    void my_returnsList() throws Exception {
        MatchEntity m1 = new MatchEntity(); m1.setUserA(1L); m1.setUserB(2L);
        MatchEntity m2 = new MatchEntity(); m2.setUserA(3L); m2.setUserB(1L);
        when(matchService.myMatches(1L)).thenReturn(List.of(m1, m2));

        mvc.perform(get("/api/match").with(authentication(TestAuth.authWithUserId(1L))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }
}