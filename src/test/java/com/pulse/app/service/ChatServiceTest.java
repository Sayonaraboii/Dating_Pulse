package com.pulse.app.service;


import com.pulse.app.entity.MatchEntity;
import com.pulse.app.entity.Message;
import com.pulse.app.repo.MatchRepo;
import com.pulse.app.repo.MessageRepo;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.lang.reflect.Field;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

public class ChatServiceTest {

    @Test
    void send_persists_andPublishes() throws Exception {
        MessageRepo messages = mock(MessageRepo.class);
        MatchRepo matches = mock(MatchRepo.class);
        SimpMessagingTemplate broker = mock(SimpMessagingTemplate.class);

        ChatService svc = new ChatService(messages, matches, broker, 12);

        MatchEntity m = new MatchEntity();
        Field idF = MatchEntity.class.getDeclaredField("id"); idF.setAccessible(true); idF.set(m, 5L);
        Field createdF = MatchEntity.class.getDeclaredField("createdAt"); createdF.setAccessible(true); createdF.set(m, Instant.now());

        m.setUserA(1L); m.setUserB(2L);
        when(matches.findById(5L)).thenReturn(Optional.of(m));
        when(messages.save(any(Message.class))).thenAnswer(inv -> inv.getArgument(0));

        Message saved = svc.send(1L, 5L, "hi");

        assertEquals("hi", saved.getText());
        verify(messages).save(any(Message.class));
        verify(broker).convertAndSend(startsWith("/topic/chat.5"), (Object) any());
    }

    @Test
    void send_whenExpired_throws() throws Exception {
        MessageRepo messages = mock(MessageRepo.class);
        MatchRepo matches = mock(MatchRepo.class);
        SimpMessagingTemplate broker = mock(SimpMessagingTemplate.class);

        ChatService svc = new ChatService(messages, matches, broker, 1);

        MatchEntity m = new MatchEntity();
        Field idF = MatchEntity.class.getDeclaredField("id"); idF.setAccessible(true); idF.set(m, 7L);
        Field createdF = MatchEntity.class.getDeclaredField("createdAt"); createdF.setAccessible(true);
        createdF.set(m, Instant.now().minus(2, ChronoUnit.HOURS));
        m.setUserA(1L); m.setUserB(2L);

        when(matches.findById(7L)).thenReturn(Optional.of(m));

        assertThrows(IllegalStateException.class, () -> svc.send(1L, 7L, "late"));

        verifyNoInteractions(messages);
        verifyNoInteractions(broker);
    }
}
