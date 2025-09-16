package com.pulse.app.repo;

import com.pulse.app.entity.MatchEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
public
class MatchRepoTest {

    @Autowired
    MatchRepo repo;

    @Test
    void findByUserAOrUserB_returnsBothSides() {
        MatchEntity m1 = new MatchEntity(); m1.setUserA(1L); m1.setUserB(2L); repo.save(m1);
        MatchEntity m2 = new MatchEntity(); m2.setUserA(3L); m2.setUserB(1L); repo.save(m2);
        MatchEntity m3 = new MatchEntity(); m3.setUserA(4L); m3.setUserB(5L); repo.save(m3);

        List<MatchEntity> forUser1 = repo.findByUserAOrUserB(1L, 1L);
        assertEquals(2, forUser1.size());
        assertTrue(forUser1.stream().allMatch(m -> m.getUserA() == 1L || m.getUserB() == 1L));
    }
}