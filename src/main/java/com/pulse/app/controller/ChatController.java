package com.pulse.app.controller;



import com.pulse.app.dto.ChatDtos;
import com.pulse.app.entity.Message;
import com.pulse.app.service.ChatService;
import jakarta.validation.Valid;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/chat")
public class ChatController {
    private final ChatService service;
    public ChatController(ChatService service) { this.service = service; }


    private long currentUserId() {
        return Long.parseLong((String) org.springframework.security.core.context.SecurityContextHolder
                .getContext().getAuthentication().getPrincipal());
    }


    @GetMapping("/history/{matchId}")
    public List<Message> history(@PathVariable long matchId) { return service.history(matchId); }


    // REST fallback для отправки (если не WS)
    @PostMapping("/send")
    public ChatDtos.MessageView sendRest(@RequestBody @Valid ChatDtos.SendMessage req) {
        var saved = service.send(currentUserId(), req.matchId(), req.text());
        return new ChatDtos.MessageView(saved.getId(), saved.getMatchId(), saved.getFromUserId(), saved.getText(), saved.getTs().toEpochMilli());
    }


    // WebSocket: клиент шлёт на /app/chat.send
    @MessageMapping("/chat.send")
    @SendTo("/topic/void") // фактическая рассылка делается вручную в сервисе; этот канал пустой
    public void wsSend(@Payload ChatDtos.SendMessage req) {
        service.send(currentUserId(), req.matchId(), req.text());
    }
}
