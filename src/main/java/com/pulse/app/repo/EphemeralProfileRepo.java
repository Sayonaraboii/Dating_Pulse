package com.pulse.app.repo;

import com.pulse.app.entity.EphemeralProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;


public interface EphemeralProfileRepo extends JpaRepository<EphemeralProfile, Long> {
    List<EphemeralProfile> findByExpiresAtAfter(Instant now);
}
