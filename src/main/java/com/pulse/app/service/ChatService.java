package com.pulse.app.service;


import com.pulse.app.dto.ChatDtos;
import com.pulse.app.entity.MatchEntity;
import com.pulse.app.entity.Message;
import com.pulse.app.repo.MatchRepo;
import com.pulse.app.repo.MessageRepo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;


@Service
public class ChatService {
    private final MessageRepo messages;
    private final MatchRepo matches;
    private final SimpMessagingTemplate broker;
    private final int ttlHours;


    public ChatService(MessageRepo messages, MatchRepo matches, SimpMessagingTemplate broker,
                       @Value("${app.chat.ttlHours}") int ttlHours) {
        this.messages = messages; this.matches = matches; this.broker = broker; this.ttlHours = ttlHours;
    }


    public Message send(long fromUserId, long matchId, String text) {
        MatchEntity m = matches.findById(matchId).orElseThrow();
// проверяем что чат не просрочен
        if (m.getCreatedAt().plus(Duration.ofHours(ttlHours)).isBefore(Instant.now())) {
            throw new IllegalStateException("Chat expired");
        }
        Message msg = new Message();
        msg.setFromUserId(fromUserId);
        msg.setMatchId(matchId);
        msg.setText(text);
        Message saved = messages.save(msg);
        broker.convertAndSend("/topic/chat."+matchId,
                new ChatDtos.MessageView(saved.getId(), matchId, fromUserId, text, saved.getTs().toEpochMilli()));
        return saved;
    }


    public List<Message> history(long matchId) {
        return messages.findByMatchIdOrderByTsAsc(matchId);
    }


    public void cleanupExpiredMessages() {
        Instant cutoff = Instant.now().minus(Duration.ofHours(ttlHours));
        messages.deleteByTsBefore(cutoff);
    }
}
