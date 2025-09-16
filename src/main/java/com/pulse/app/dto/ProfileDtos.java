package com.pulse.app.dto;


import jakarta.validation.constraints.*;


public class ProfileDtos {
    public record UpsertProfile(
            @NotBlank String displayName,
            @Size(max = 140) String bio,
            @NotNull Double lat,
            @NotNull Double lon,
            @Min(18) @Max(99) int age,
            @NotBlank String gender,
            @NotBlank String lookingFor
    ) {}


    public record ProfileView(
            long userId, String displayName, String bio,
            double lat, double lon, int age, String gender,
            String photoUrl, long expiresAtEpochMs
    ) {}
}
