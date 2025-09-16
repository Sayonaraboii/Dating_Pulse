package com.pulse.app.entity;


import jakarta.persistence.*;

import java.time.Instant;


@Entity
@Table(name = "matches")
public class MatchEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long userA;
    private Long userB;
    private Instant createdAt = Instant.now();


    public Long getId() { return id; }
    public Long getUserA() { return userA; }
    public void setUserA(Long userA) { this.userA = userA; }
    public Long getUserB() { return userB; }
    public void setUserB(Long userB) { this.userB = userB; }
    public Instant getCreatedAt() { return createdAt; }
}
