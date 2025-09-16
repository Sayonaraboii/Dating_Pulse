package com.pulse.app.entity;


import jakarta.persistence.*;

import java.time.Instant;


@Entity
@Table(name = "photos")
public class Photo {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long userId;
    private String path;
    private Instant createdAt = Instant.now();


    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }
    public Instant getCreatedAt() { return createdAt; }
}
