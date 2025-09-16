package com.pulse.app.dto;


import jakarta.validation.constraints.NotBlank;


public class ChatDtos {
    public record SendMessage(long matchId, @NotBlank String text) {}
    public record MessageView(long id, long matchId, long fromUserId, String text, long tsEpochMs) {}
}
