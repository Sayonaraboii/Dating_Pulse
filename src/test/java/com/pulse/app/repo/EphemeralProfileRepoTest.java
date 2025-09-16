package com.pulse.app.repo;


import com.pulse.app.entity.EphemeralProfile;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
public
class EphemeralProfileRepoTest {

    @Autowired
    EphemeralProfileRepo repo;

    @Test
    void findByExpiresAtAfter_returnsOnlyActive() {
        EphemeralProfile active = new EphemeralProfile();
        active.setUserId(1L);
        active.setDisplayName("Active");
        active.setLat(55.75); active.setLon(37.61);
        active.setAge(25); active.setGender("f"); active.setLookingFor("m");
        active.setExpiresAt(Instant.now().plusSeconds(3600));
        repo.save(active);

        EphemeralProfile expired = new EphemeralProfile();
        expired.setUserId(2L);
        expired.setDisplayName("Expired");
        expired.setLat(55.75); expired.setLon(37.61);
        expired.setAge(25); expired.setGender("f"); expired.setLookingFor("m");
        expired.setExpiresAt(Instant.now().minusSeconds(1));
        repo.save(expired);

        List<EphemeralProfile> list = repo.findByExpiresAtAfter(Instant.now());
        assertEquals(1, list.size());
        assertEquals(1L, list.get(0).getUserId());
    }
}
