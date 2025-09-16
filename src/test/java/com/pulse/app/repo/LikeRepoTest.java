package com.pulse.app.repo;

import com.pulse.app.entity.LikeEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
public
class LikeRepoTest {

    @Autowired
    LikeRepo repo;

    @Test
    void existsAndFindByFromTo_ok() {
        LikeEntity l = new LikeEntity();
        l.setFromUserId(1L);
        l.setToUserId(2L);
        repo.save(l);

        assertTrue(repo.existsByFromUserIdAndToUserId(1L, 2L));

        Optional<LikeEntity> back = repo.findByFromUserIdAndToUserId(1L, 2L);
        assertTrue(back.isPresent());
        assertEquals(1L, back.get().getFromUserId());
        assertEquals(2L, back.get().getToUserId());
    }
}