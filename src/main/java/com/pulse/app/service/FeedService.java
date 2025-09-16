package com.pulse.app.service;


import com.pulse.app.dto.ProfileDtos;
import com.pulse.app.repo.EphemeralProfileRepo;
import com.pulse.app.util.GeoUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;


@Service
public class FeedService {
    private final EphemeralProfileRepo profiles;
    private final int activityMinutes;
    private final double radiusKm;


    public FeedService(EphemeralProfileRepo profiles,
                       @Value("${app.feed.activityMinutes}") int activityMinutes,
                       @Value("${app.feed.radiusKm}") double radiusKm) {
        this.profiles = profiles; this.activityMinutes = activityMinutes; this.radiusKm = radiusKm;
    }


    public List<ProfileDtos.ProfileView> nearby(double lat, double lon) {
        var now = Instant.now();
        var activeAfter = now.minus(Duration.ofMinutes(activityMinutes));
        return profiles.findByExpiresAtAfter(now).stream()
                .filter(p -> p.getUpdatedAt()!=null && p.getUpdatedAt().isAfter(activeAfter))
                .filter(p -> p.getLat()!=null && p.getLon()!=null)
                .filter(p -> GeoUtil.haversineKm(lat, lon, p.getLat(), p.getLon()) <= radiusKm)
                .map(p -> new ProfileDtos.ProfileView(
                        p.getUserId(), p.getDisplayName(), p.getBio(),
                        p.getLat(), p.getLon(), p.getAge(), p.getGender(),
                        p.getPhotoPath(), p.getExpiresAt().toEpochMilli()))
                .collect(Collectors.toList());
    }
}
