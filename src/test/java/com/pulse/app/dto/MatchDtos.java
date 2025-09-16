package com.pulse.app.dto;


public class MatchDtos {
    public record LikeRequest(long targetUserId) {}
    public record MatchView(long matchId, long userA, long userB, long createdAtEpochMs) {}
}