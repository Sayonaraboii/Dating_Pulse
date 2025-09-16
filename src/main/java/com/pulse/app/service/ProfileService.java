package com.pulse.app.service;


import com.pulse.app.dto.ProfileDtos;
import com.pulse.app.entity.EphemeralProfile;
import com.pulse.app.repo.EphemeralProfileRepo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;


@Service
public class ProfileService {
    private final EphemeralProfileRepo repo;
    private final String uploadDir;
    private final int ttlHours;


    public ProfileService(EphemeralProfileRepo repo,
                          @Value("${app.files.upload-dir}") String uploadDir,
                          @Value("${app.profile.ttlHours}") int ttlHours) {
        this.repo = repo; this.uploadDir = uploadDir; this.ttlHours = ttlHours;
        new File(uploadDir).mkdirs();
    }


    public EphemeralProfile upsert(long userId, ProfileDtos.UpsertProfile dto, MultipartFile photo) throws IOException {
        EphemeralProfile p = repo.findById(userId).orElseGet(EphemeralProfile::new);
        p.setUserId(userId);
        p.setDisplayName(dto.displayName());
        p.setBio(dto.bio());
        p.setLat(dto.lat());
        p.setLon(dto.lon());
        p.setAge(dto.age());
        p.setGender(dto.gender());
        p.setLookingFor(dto.lookingFor());
        p.setUpdatedAt(Instant.now());
        p.setExpiresAt(Instant.now().plus(Duration.ofHours(ttlHours)));
        if (photo != null && !photo.isEmpty()) {
            String fname = "u"+userId+"_"+System.currentTimeMillis()+".jpg";
            File dest = new File(uploadDir, fname);
            photo.transferTo(dest);
            p.setPhotoPath("/uploads/"+fname);
        }
        return repo.save(p);
    }


    public Optional<EphemeralProfile> get(long userId) { return repo.findById(userId); }


    public void cleanupExpiredProfiles() {
        repo.findAll().stream()
                .filter(p -> p.getExpiresAt()!=null && p.getExpiresAt().isBefore(Instant.now()))
                .forEach(p -> repo.deleteById(p.getUserId()));
    }
}
