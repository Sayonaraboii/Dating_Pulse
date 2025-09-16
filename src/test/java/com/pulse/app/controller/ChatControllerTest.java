package com.pulse.app.controller;


import com.pulse.app.config.SecurityConfig;
import com.pulse.app.entity.Message;
import com.pulse.app.service.ChatService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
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

@WebMvcTest(controllers = ChatController.class)
@Import(SecurityConfig.class)
class ChatControllerTest {

    @Autowired MockMvc mvc;
    @MockBean
    ChatService chatService;

    @Test
    void history_returnsMessages() throws Exception {
        Message m1 = new Message();
        Message m2 = new Message();
        when(chatService.history(5L)).thenReturn(List.of(m1, m2));

        mvc.perform(get("/api/chat/history/5").with(authentication(TestAuth.authWithUserId(1L))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void sendRest_returnsMessageView() throws Exception {
        Message saved = new Message();
        saved.setMatchId(7L);
        saved.setText("hi");
        saved.setTs(Instant.now());

        when(chatService.send(eq(1L), eq(7L), eq("hi"))).thenReturn(saved);

        mvc.perform(post("/api/chat/send")
                        .with(authentication(TestAuth.authWithUserId(1L)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"matchId\":7,\"text\":\"hi\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.matchId", is(7)))
                .andExpect(jsonPath("$.text", is("hi")));
    }
}