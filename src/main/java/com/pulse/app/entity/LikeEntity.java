package com.pulse.app.entity;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "likes")
public class LikeEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long fromUserId;
    private Long toUserId;
    private Instant createdAt = Instant.now();


    public Long getId() { return id; }
    public Long getFromUserId() { return fromUserId; }
    public void setFromUserId(Long fromUserId) { this.fromUserId = fromUserId; }
    public Long getToUserId() { return toUserId; }
    public void setToUserId(Long toUserId) { this.toUserId = toUserId; }
    public Instant getCreatedAt() { return createdAt; }
}
