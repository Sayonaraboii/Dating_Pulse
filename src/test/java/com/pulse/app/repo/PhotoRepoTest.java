package com.pulse.app.repo;


import com.pulse.app.entity.Photo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
class PhotoRepoTest {

    @Autowired
    PhotoRepo repo;

    @Test
    void findByUserId_ok() {
        Photo p1 = new Photo(); p1.setUserId(10L); p1.setPath("/u10/a.jpg"); repo.save(p1);
        Photo p2 = new Photo(); p2.setUserId(10L); p2.setPath("/u10/b.jpg"); repo.save(p2);
        Photo p3 = new Photo(); p3.setUserId(11L); p3.setPath("/u11/c.jpg"); repo.save(p3);

        List<Photo> u10 = repo.findByUserId(10L);
        assertEquals(2, u10.size());
        assertTrue(u10.stream().allMatch(p -> p.getPath().startsWith("/u10/")));
    }
}