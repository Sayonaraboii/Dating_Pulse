package com.pulse.app.entity;


import jakarta.persistence.*;

import java.time.Instant;


@Entity
@Table(name = "users")
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @Column(unique = true)
    private String phoneOrEmail;


    private Instant createdAt = Instant.now();


    // getters/setters
    public Long getId() { return id; }
    public String getPhoneOrEmail() { return phoneOrEmail; }
    public void setPhoneOrEmail(String phoneOrEmail) { this.phoneOrEmail = phoneOrEmail; }
    public Instant getCreatedAt() { return createdAt; }
}
