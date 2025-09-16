package com.pulse.app.dto;


import jakarta.validation.constraints.NotBlank;


public class AuthDtos {
    public record RequestCode(@NotBlank String channel, @NotBlank String value) {}
    public record VerifyCode(@NotBlank String channel, @NotBlank String value, @NotBlank String code) {}
    public record TokenResponse(String token) {}
}
