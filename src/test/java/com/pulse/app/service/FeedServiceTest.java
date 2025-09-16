package com.pulse.app.service;



import com.pulse.app.dto.ProfileDtos;
import com.pulse.app.entity.EphemeralProfile;
import com.pulse.app.repo.EphemeralProfileRepo;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class FeedServiceTest {

    @Test
    void nearby_filtersByActivityAndRadius() {
        EphemeralProfileRepo repo = mock(EphemeralProfileRepo.class);

        EphemeralProfile near = new EphemeralProfile();
        near.setUserId(1L);
        near.setDisplayName("Near");
        near.setLat(55.751244);
        near.setLon(37.618423);
        near.setUpdatedAt(Instant.now());
        near.setExpiresAt(Instant.now().plusSeconds(3600));

        EphemeralProfile far = new EphemeralProfile();
        far.setUserId(2L);
        far.setDisplayName("Far");
        far.setLat(56.5);
        far.setLon(40.0);
        far.setUpdatedAt(Instant.now());
        far.setExpiresAt(Instant.now().plusSeconds(3600));

        when(repo.findByExpiresAtAfter(any(Instant.class)))
                .thenReturn(List.of(near, far));

        FeedService svc = new FeedService(repo, 120, 10.0);

        List<ProfileDtos.ProfileView> out = svc.nearby(55.751244, 37.618423);

        assertTrue(out.stream().anyMatch(p -> p.displayName().equals("Near")));
        assertTrue(out.stream().noneMatch(p -> p.displayName().equals("Far")));
    }
}